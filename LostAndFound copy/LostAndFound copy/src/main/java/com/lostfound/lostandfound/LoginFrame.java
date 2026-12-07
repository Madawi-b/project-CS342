package com.lostfound.lostandfound;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author rekad
 */


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.*;

public class LoginFrame extends JFrame implements ActionListener {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        super("Lost & Found - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // NORTH: title
        JLabel title = new JLabel("Campus Lost & Found", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        // CENTER: form (2 rows, 2 columns)
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        form.add(new JLabel("University email:"));
        emailField = new JTextField(20);
        form.add(emailField);
        form.add(new JLabel("Password:"));
        passwordField = new JPasswordField(20);
        form.add(passwordField);
        add(form, BorderLayout.CENTER);

        // SOUTH: buttons
        JPanel buttons = new JPanel(new FlowLayout());
        loginButton = new JButton("Login");
        registerButton = new JButton("Create account");
        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
        buttons.add(loginButton);
        buttons.add(registerButton);
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginButton); // Enter key = Login
        pack();
        setLocationRelativeTo(null);                 // center on screen
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            handleLogin();
        } else if (e.getSource() == registerButton) {
            new RegisterFrame().setVisible(true);
            dispose();
        }
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (ValidationUtil.isBlank(email) || password.isEmpty()) {
            showError("Please enter your email and password.");
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            showError("Please enter a valid university email (example@qu.edu.sa).");
            return;
        }

        try {
            User user = userDAO.login(email, password);
            if (user == null) {
                showError("Invalid email or password.");
                passwordField.setText("");
                return;
            }
            openHome(user);
        } catch (SQLException ex) {
            showError("Could not connect to the database. Please try again later.");
        }
    }

    private void openHome(User user) {
        if (user.isAdmin()) {
        new AdminPanel(user.getStudentId(), user.getFullName()).setVisible(true);
    } else {
        new StudentHome(user).setVisible(true);
    }
        dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
