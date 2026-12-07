package com.lostfound.lostandfound;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author rekad
 */

public class User {

    private final long studentId;
    private final String studentNumber;
    private final String fullName;
    private final String email;
    private final String role;

    public User(long studentId, String studentNumber, String fullName, String email, String role) {
        this.studentId = studentId;
        this.studentNumber = studentNumber;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public long getStudentId()       { return studentId; }
    public String getStudentNumber() { return studentNumber; }
    public String getFullName()      { return fullName; }
    public String getEmail()         { return email; }
    public String getRole()          { return role; }

    public boolean isAdmin() {
        return "Admin".equals(role);
    }
}
