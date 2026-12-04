package com.lostfound.lostandfound;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Student 1 - Items Management.
 * All SQL for the items table (INSERT / UPDATE / DELETE / SELECT).
 * Every method opens its own connection with DatabaseConnection.getConnection().
 */
public class ItemDAO {

    // ---------- INSERT ----------
    /** Saves a new report. Status is always 'Open' for a new report. Returns the new item_id. */
    public long addItem(Item item) throws SQLException {
        String sql = "INSERT INTO items "
                + "(title, description, report_type, category_id, location, item_date, status, reported_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'Open', ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getTitle());
            ps.setString(2, item.getDescription());
            ps.setString(3, item.getReportType());
            ps.setInt(4, item.getCategoryId());
            ps.setString(5, item.getLocation());
            ps.setDate(6, Date.valueOf(item.getItemDate()));
            ps.setLong(7, item.getReportedBy());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : -1;
            }
        }
    }

    // ---------- UPDATE (edit data) ----------
    /** Edits a report. Only the owner can edit, and a Returned item cannot be edited. */
    public boolean updateItem(Item item) throws SQLException {
        String sql = "UPDATE items SET title = ?, description = ?, report_type = ?, "
                + "category_id = ?, location = ?, item_date = ? "
                + "WHERE item_id = ? AND reported_by = ? AND status <> 'Returned'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getTitle());
            ps.setString(2, item.getDescription());
            ps.setString(3, item.getReportType());
            ps.setInt(4, item.getCategoryId());
            ps.setString(5, item.getLocation());
            ps.setDate(6, Date.valueOf(item.getItemDate()));
            ps.setLong(7, item.getItemId());
            ps.setLong(8, item.getReportedBy());
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- UPDATE (change status) ----------
    /**
     * Changes the status between Open and Closed.
     * 'Returned' is NOT allowed here: it is set automatically by the database
     * trigger when the admin approves a claim (Student 4's part).
     */
    public boolean changeStatus(long itemId, long studentId, String newStatus) throws SQLException {
        if (!"Open".equals(newStatus) && !"Closed".equals(newStatus)) {
            throw new IllegalArgumentException("Status can only be changed to Open or Closed.");
        }
        String sql = "UPDATE items SET status = ? "
                + "WHERE item_id = ? AND reported_by = ? AND status <> 'Returned'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setLong(2, itemId);
            ps.setLong(3, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- DELETE ----------
    /** Deletes a report (owner only, and not if it was already Returned). */
    public boolean deleteItem(long itemId, long studentId) throws SQLException {
        String sql = "DELETE FROM items "
                + "WHERE item_id = ? AND reported_by = ? AND status <> 'Returned'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, itemId);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- SELECT ----------
    /** All reports created by one student, newest first. */
    public List<Item> getItemsByStudent(long studentId) throws SQLException {
        String sql = "SELECT i.item_id, i.title, i.description, i.report_type, i.category_id, "
                + "c.category_name, i.location, i.item_date, i.status, i.reported_by "
                + "FROM items i "
                + "JOIN item_categories c ON c.category_id = i.category_id "
                + "WHERE i.reported_by = ? "
                + "ORDER BY i.created_at DESC, i.item_id DESC";
        List<Item> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readItem(rs));
                }
            }
        }
        return list;
    }

    /** Categories for the JComboBox (read only; managing them is Student 4's job). */
    public List<Category> getCategories() throws SQLException {
        String sql = "SELECT category_id, category_name FROM item_categories ORDER BY category_name";
        List<Category> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("category_id"), rs.getString("category_name")));
            }
        }
        return list;
    }

    // converts one row of the ResultSet into an Item object
    private Item readItem(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setItemId(rs.getLong("item_id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setReportType(rs.getString("report_type"));
        item.setCategoryId(rs.getInt("category_id"));
        item.setCategoryName(rs.getString("category_name"));
        item.setLocation(rs.getString("location"));
        item.setItemDate(rs.getDate("item_date").toLocalDate());
        item.setStatus(rs.getString("status"));
        item.setReportedBy(rs.getLong("reported_by"));
        return item;
    }
}
