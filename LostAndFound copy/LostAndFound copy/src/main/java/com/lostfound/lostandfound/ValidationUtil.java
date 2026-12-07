package com.lostfound.lostandfound;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author rekad
 */

import java.util.regex.Pattern;

public class ValidationUtil {

    // any characters allowed in emails, then exactly @qu.edu.sa at the end
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@qu\\.edu\\.sa$", Pattern.CASE_INSENSITIVE);

    // exactly 9 digits
    private static final Pattern STUDENT_NUMBER_PATTERN =
            Pattern.compile("^\\d{9}$");

    private ValidationUtil() { }

    // true if the field is null, empty, or only spaces
    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidStudentNumber(String number) {
        return number != null && STUDENT_NUMBER_PATTERN.matcher(number.trim()).matches();
    }

    // returns null if the password is strong enough, otherwise the reason it is not
    public static String checkPassword(String password) {
        if (password == null || password.length() < 8) {
            return "Password must be at least 8 characters.";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "Password must contain an uppercase letter.";
        }
        if (!password.matches(".*[a-z].*")) {
            return "Password must contain a lowercase letter.";
        }
        if (!password.matches(".*\\d.*")) {
            return "Password must contain a digit.";
        }
        if (!password.matches(".*[^A-Za-z0-9].*")) {   // remove this block to drop the symbol rule
            return "Password must contain a symbol (e.g. @ # ! $).";
        }
        return null;
    }
}
