package com.lostfound.lostandfound;

public class LostAndFound {

    public static void main(String[] args) {
        // 1) check the database connection
        try (java.sql.Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Connected to: " + conn.getCatalog());
        } catch (java.sql.SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
            return;
        }

        // 2) TEMPORARY: open the Items screen for the test student (student_id = 1).
        //    Later, Student 5's login screen will call ItemsFrame.open(loggedInStudentId).
        ItemsFrame.open(1L);
    }
}
