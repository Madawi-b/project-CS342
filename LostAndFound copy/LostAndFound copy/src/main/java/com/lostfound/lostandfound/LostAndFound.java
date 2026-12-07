/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.lostfound.lostandfound;

/**
 *
 * @author rekad
 */
public class LostAndFound {
/*
 public static void main(String[] args) {
    try (java.sql.Connection conn = DatabaseConnection.getConnection()) {
        System.out.println("Connected to: " + conn.getCatalog());
    } catch (java.sql.SQLException e) {
        System.out.println("Connection failed: " + e.getMessage());
    }
    
    String h1 = PasswordUtil.hashPassword("Test@123");
String h2 = PasswordUtil.hashPassword("Test@123");
System.out.println("Hash 1: " + h1);
System.out.println("Hash 2: " + h2);
System.out.println("Correct password: " + PasswordUtil.verifyPassword("Test@123", h1));
System.out.println("Wrong password:   " + PasswordUtil.verifyPassword("wrong", h1));


// Test 3: validation
System.out.println("Valid email:       " + ValidationUtil.isValidEmail("441234567@qu.edu.sa"));
System.out.println("Gmail rejected:    " + ValidationUtil.isValidEmail("test@gmail.com"));
System.out.println("Valid number:      " + ValidationUtil.isValidStudentNumber("441234567"));
System.out.println("Short number:      " + ValidationUtil.isValidStudentNumber("12345"));
System.out.println("Weak password:     " + ValidationUtil.checkPassword("abc"));
System.out.println("Strong password:   " + ValidationUtil.checkPassword("Test@123"));

// Test 4: register + login
try {
    UserDAO dao = new UserDAO();
    if (!dao.emailExists("441234567@qu.edu.sa")) {
        System.out.println("Registered: "
            + dao.register("441234567", "Test Student", "441234567@qu.edu.sa", "Test@123"));
    } else {
        System.out.println("Test user already exists, skipping register.");
    }
    User u = dao.login("441234567@qu.edu.sa", "Test@123");
    System.out.println("Login correct:  " + (u != null ? u.getFullName() + " (" + u.getRole() + ")" : "null"));
    System.out.println("Login wrong pw: " + dao.login("441234567@qu.edu.sa", "Wrong@123"));
    System.out.println("Login no user:  " + dao.login("999999999@qu.edu.sa", "Test@123"));
} catch (java.sql.SQLException e) {
    System.out.println("Database error: " + e.getMessage());
}

}*/
    public static void main(String[] args) {
    new LoginFrame().setVisible(true);
}
}


