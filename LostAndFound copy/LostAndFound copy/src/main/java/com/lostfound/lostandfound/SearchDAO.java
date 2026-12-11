package com.lostfound.lostandfound;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SearchDAO {

    public List<Item> search(String keyword, int categoryId, String type,
                             String location, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT i.item_id, i.title, i.description, i.report_type, i.category_id, "
                + "c.category_name, i.location, i.item_date, i.status, i.reported_by "
                + "FROM items i "
                + "JOIN item_categories c ON c.category_id = i.category_id "
                + "WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            // The keyword matches every title, but only the descriptions of Lost items.
            // Descriptions of Found items are hidden, so they must not be searchable either.
            sql.append(" AND (i.title LIKE ? OR (i.report_type = 'Lost' AND i.description LIKE ?))");
            String pattern = "%" + escapeLike(keyword.trim()) + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (categoryId > 0) {
            sql.append(" AND i.category_id = ?");
            params.add(categoryId);
        }
        if (type != null && !type.isBlank()) {
            sql.append(" AND i.report_type = ?");
            params.add(type);
        }
        if (location != null && !location.isBlank()) {
            sql.append(" AND i.location LIKE ?");
            params.add("%" + escapeLike(location.trim()) + "%");
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND i.status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY i.item_date DESC, i.item_id DESC");

        List<Item> results = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(readItem(rs));
                }
            }
        }
        return results;
    }

    private String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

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
