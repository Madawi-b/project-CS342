
package com.lostfound.lostandfound;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Student 3 - Claims Management.
 * Handles database operations for ownership claims.
 */
public class ClaimDAO {

    private final long studentId;

    public ClaimDAO(long studentId) {
        this.studentId = studentId;
    }

    // Check student permissions
    private void requireStudent(Connection conn)
            throws SQLException {

        String sql = "SELECT 1 FROM students "
                + "WHERE student_id = ? AND role = 'Student'";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "You are not authorized.", "45000");
                }
            }
        }
    }

    // Check for duplicate pending claims
    public boolean checkDuplicateClaim(long itemId)
            throws SQLException {

        String sql = "SELECT 1 FROM claims "
                + "WHERE item_id = ? AND student_id = ? "
                + "AND status = 'Pending'";

        try (Connection conn = DatabaseConnection.getConnection()) {

            requireStudent(conn);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, itemId);
                ps.setLong(2, studentId);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    // Submit a new ownership claim
    public boolean submitClaim(long itemId, String reason,
            String ownershipProof) throws SQLException {

        if (reason == null || reason.trim().isEmpty()
                || ownershipProof == null
                || ownershipProof.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please enter the reason and ownership proof.");
        }

        if (checkDuplicateClaim(itemId)) {
            throw new SQLException(
                    "You already have a pending claim for this item.",
                    "45000");
        }

        String details = "Reason: " + reason.trim()
                + "\nOwnership Proof: " + ownershipProof.trim();

        String sql = "INSERT INTO claims "
                + "(item_id, student_id, claim_details, status) "
                + "VALUES (?, ?, ?, 'Pending')";

        try (Connection conn = DatabaseConnection.getConnection()) {

            requireStudent(conn);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, itemId);
                ps.setLong(2, studentId);
                ps.setString(3, details);

                return ps.executeUpdate() == 1;
            }
        }
    }

    // Get claims submitted by the current student
    public List<Claim> getStudentClaims() throws SQLException {

        String sql = "SELECT cl.claim_id, cl.item_id, "
                + "cl.student_id, i.title, cl.claim_details, "
                + "cl.status, cl.reviewed_by, "
                + "cl.reviewed_at, cl.created_at "
                + "FROM claims cl "
                + "JOIN items i ON i.item_id = cl.item_id "
                + "WHERE cl.student_id = ? "
                + "ORDER BY cl.created_at DESC";

        List<Claim> claims = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection()) {

            requireStudent(conn);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setLong(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        Claim claim = new Claim();

                        claim.setClaimId(rs.getLong("claim_id"));
                        claim.setItemId(rs.getLong("item_id"));
                        claim.setStudentId(rs.getLong("student_id"));
                        claim.setItemTitle(rs.getString("title"));
                        claim.setClaimDetails(
                                rs.getString("claim_details"));
                        claim.setStatus(rs.getString("status"));

                        long reviewer = rs.getLong("reviewed_by");
                        claim.setReviewedBy(
                                rs.wasNull() ? null : reviewer);

                        Timestamp reviewedAt =
                                rs.getTimestamp("reviewed_at");

                        if (reviewedAt != null) {
                            claim.setReviewedAt(
                                    reviewedAt.toLocalDateTime());
                        }

                        claim.setCreatedAt(
                                rs.getTimestamp("created_at")
                                        .toLocalDateTime());

                        claims.add(claim);
                    }
                }
            }
        }

        return claims;
    }

    // Get open Found items available for claims
    public List<Item> getAvailableItems() throws SQLException {

        String sql = "SELECT item_id, title, description, "
                + "report_type, status, location "
                + "FROM items "
                + "WHERE report_type = 'Found' "
                + "AND status = 'Open' "
                + "ORDER BY created_at DESC";

        List<Item> items = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection()) {

            requireStudent(conn);

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Item item = new Item();

                    item.setItemId(rs.getLong("item_id"));
                    item.setTitle(rs.getString("title"));
                    item.setDescription(rs.getString("description"));
                    item.setReportType(rs.getString("report_type"));
                    item.setStatus(rs.getString("status"));
                    item.setLocation(rs.getString("location"));

                    items.add(item);
                }
            }
        }

        return items;
    }
}
