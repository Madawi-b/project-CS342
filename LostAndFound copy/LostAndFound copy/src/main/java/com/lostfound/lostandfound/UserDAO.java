package com.lostfound.lostandfound;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author rekad
 */


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // ---------- checks before registering ----------

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();              // true if a row was found
            }
        }
    }

    public boolean studentNumberExists(String studentNumber) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE student_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ---------- REGISTER (INSERT) ----------

    public boolean register(String studentNumber, String fullName,
                            String email, String password) throws SQLException {
        String sql = "INSERT INTO students (student_number, full_name, email, password_hash) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNumber.trim());
            ps.setString(2, fullName.trim());
            ps.setString(3, email.trim().toLowerCase());
            ps.setString(4, PasswordUtil.hashPassword(password));  // never the plain password
            int rows = ps.executeUpdate();
            return rows == 1;
        }
    }

    // ---------- LOGIN (SELECT) ----------
    // returns the User if email + password are correct, otherwise null

    public User login(String email, String password) throws SQLException {
        String sql = "SELECT student_id, student_number, full_name, email, password_hash, role "
                   + "FROM students WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;                                   // no such email
                }
                String storedHash = rs.getString("password_hash");
                if (!PasswordUtil.verifyPassword(password, storedHash)) {
                    return null;                                   // wrong password
                }
                return new User(
                        rs.getLong("student_id"),
                        rs.getString("student_number"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("role"));
            }
        }
    }
}
