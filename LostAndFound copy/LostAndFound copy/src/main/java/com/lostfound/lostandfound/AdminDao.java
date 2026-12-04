/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.lostfound.lostandfound;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * AdminDao - all database operations for the Admin Panel (Student 4).
 * Requires DatabaseConnection.getConnection() from Student 5.
 * All queries use PreparedStatement (prevents SQL injection).
 * Every operation first checks that the acting user is an Admin.
 */
public class AdminDao {

    private final long adminId;

    public AdminDao(long adminId) {
        this.adminId = adminId;
    }

    // ---------------- Authorization ----------------

    /** Throws if the acting user is not an Admin (SQLState 45000 = message is safe to show). */
    private void requireAdmin(Connection c) throws SQLException {

        String sql = "SELECT 1 FROM students WHERE student_id = ? AND role = 'Admin'";

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, adminId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "You are not authorized to perform this action.", "45000");
                }
            }
        }
    }

    // ---------------- Items ----------------

    /** Columns: item_id, title, category_name, report_type, location, status, reporter name */
    public List<Object[]> getAllItems() throws SQLException {

        String sql = "SELECT i.item_id, i.title, c.category_name, i.report_type, i.location, i.status, s.full_name "
                   + "FROM items i "
                   + "JOIN item_categories c ON c.category_id = i.category_id "
                   + "JOIN students s ON s.student_id = i.reported_by "
                   + "ORDER BY i.created_at DESC";

        List<Object[]> rows = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getLong(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6),
                        rs.getString(7)
                    });
                }
            }
        }

        return rows;
    }

    public boolean updateItem(long itemId, String title, int categoryId,
                              String location, String status) throws SQLException {

        String sql = "UPDATE items SET title = ?, category_id = ?, location = ?, status = ? WHERE item_id = ?";

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setString(1, title);
                ps.setInt(2, categoryId);
                ps.setString(3, location);
                ps.setString(4, status);
                ps.setLong(5, itemId);

                return ps.executeUpdate() == 1;
            }
        }
    }

    public boolean deleteItem(long itemId) throws SQLException {

        String sql = "DELETE FROM items WHERE item_id = ?";

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setLong(1, itemId);

                return ps.executeUpdate() == 1;
            }
        }
    }

    // ---------------- Claims ----------------

    /**
     * Columns: claim_id, item title, student name, claim_details, status, created_at
     *
     * @param status "Pending", "Approved", "Rejected", or null for all claims
     */
    public List<Object[]> getClaims(String status) throws SQLException {

        String base = "SELECT cl.claim_id, i.title, s.full_name, cl.claim_details, cl.status, cl.created_at "
                    + "FROM claims cl "
                    + "JOIN items i ON i.item_id = cl.item_id "
                    + "JOIN students s ON s.student_id = cl.student_id ";

        String sql = (status == null)
                ? base + "ORDER BY cl.created_at DESC"
                : base + "WHERE cl.status = ? ORDER BY cl.created_at DESC";

        List<Object[]> rows = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                if (status != null) {
                    ps.setString(1, status);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        rows.add(new Object[]{
                            rs.getLong(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getString(4),
                            rs.getString(5),
                            rs.getTimestamp(6)
                        });
                    }
                }
            }
        }

        return rows;
    }

    /**
     * Approves a claim. The trigger marks the item as Returned.
     * Then the other pending claims on the same item are rejected,
     * all in ONE transaction.
     *
     * @return false if the claim was already reviewed.
     */
    public boolean approveClaim(long claimId) throws SQLException {

        String approve = "UPDATE claims SET status = 'Approved', reviewed_by = ? "
                       + "WHERE claim_id = ? AND status = 'Pending'";

        String rejectOthers = "UPDATE claims SET status = 'Rejected', reviewed_by = ? "
                            + "WHERE item_id = (SELECT item_id FROM (SELECT item_id FROM claims WHERE claim_id = ?) t) "
                            + "AND claim_id <> ? AND status = 'Pending'";

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            c.setAutoCommit(false);

            try (PreparedStatement ps1 = c.prepareStatement(approve);
                 PreparedStatement ps2 = c.prepareStatement(rejectOthers)) {

                ps1.setLong(1, adminId);
                ps1.setLong(2, claimId);

                if (ps1.executeUpdate() != 1) {
                    c.rollback();
                    return false;
                }

                ps2.setLong(1, adminId);
                ps2.setLong(2, claimId);
                ps2.setLong(3, claimId);

                ps2.executeUpdate();

                c.commit();

                return true;

            } catch (SQLException e) {
                c.rollback();
                throw e;

            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    /** @return false if the claim was already reviewed. */
    public boolean rejectClaim(long claimId) throws SQLException {

        String sql = "UPDATE claims SET status = 'Rejected', reviewed_by = ? "
                   + "WHERE claim_id = ? AND status = 'Pending'";

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setLong(1, adminId);
                ps.setLong(2, claimId);

                return ps.executeUpdate() == 1;
            }
        }
    }

    // ---------------- Categories ----------------

    /** Columns: category_id, category_name, description */
    public List<Object[]> getCategories() throws SQLException {

        String sql = "SELECT category_id, category_name, description "
                   + "FROM item_categories ORDER BY category_name";

        List<Object[]> rows = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3)
                    });
                }
            }
        }

        return rows;
    }

    public boolean addCategory(String name, String description) throws SQLException {

        String sql = "INSERT INTO item_categories (category_name, description) VALUES (?, ?)";

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, (description == null || description.isEmpty()) ? null : description);

                return ps.executeUpdate() == 1;
            }
        }
    }

    public boolean updateCategory(int id, String name, String description) throws SQLException {

        String sql = "UPDATE item_categories SET category_name = ?, description = ? WHERE category_id = ?";

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, (description == null || description.isEmpty()) ? null : description);
                ps.setInt(3, id);

                return ps.executeUpdate() == 1;
            }
        }
    }

    public int countItemsInCategory(int id) throws SQLException {

        String sql = "SELECT COUNT(*) FROM items WHERE category_id = ?";

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        }
    }

    public boolean deleteCategory(int id) throws SQLException {

        String sql = "DELETE FROM item_categories WHERE category_id = ?";

        try (Connection c = DatabaseConnection.getConnection()) {

            requireAdmin(c);

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setInt(1, id);

                return ps.executeUpdate() == 1;
            }
        }
    }
}
