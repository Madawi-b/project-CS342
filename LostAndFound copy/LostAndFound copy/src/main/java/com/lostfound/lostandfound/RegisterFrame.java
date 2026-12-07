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

public class RegisterFrame extends JFrame implements ActionListener {

    private JTextField studentNumberField;
    private JTextField fullNameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JButton registerButton;
    private JButton backButton;
    private final UserDAO userDAO = new UserDAO();

    public RegisterFrame() {
        super("Lost & Found - Create Account");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Create a new account", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        form.add(new JLabel("Student number (9 digits):"));
        studentNumberField = new JTextField(20);
        form.add(studentNumberField);

        form.add(new JLabel("Full name:"));
        fullNameField = new JTextField(20);
        form.add(fullNameField);

        form.add(new JLabel("University email:"));
        emailField = new JTextField(20);
        form.add(emailField);

        form.add(new JLabel("Password:"));
        passwordField = new JPasswordField(20);
        form.add(passwordField);

        form.add(new JLabel("Confirm password:"));
        confirmField = new JPasswordField(20);
        form.add(confirmField);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout());
        registerButton = new JButton("Register");
        backButton = new JButton("Back to login");
        registerButton.addActionListener(this);
        backButton.addActionListener(this);
        buttons.add(registerButton);
        buttons.add(backButton);
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(registerButton);
        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == registerButton) {
            handleRegister();
        } else if (e.getSource() == backButton) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private void handleRegister() {
        String number = studentNumberField.getText().trim();
        String name = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        // 1) input validation
        if (ValidationUtil.isBlank(number) || ValidationUtil.isBlank(name)
                || ValidationUtil.isBlank(email) || password.isEmpty() || confirm.isEmpty()) {
            showError("All fields are required.");
            return;
        }
        if (!ValidationUtil.isValidStudentNumber(number)) {
            showError("Student number must be exactly 9 digits.");
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            showError("Email must be a university email ending with @qu.edu.sa.");
            return;
        }
        String passwordProblem = ValidationUtil.checkPassword(password);
        if (passwordProblem != null) {
            showError(passwordProblem);
            return;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }

        // 2) database checks + insert
        try {
            if (userDAO.studentNumberExists(number)) {
                showWarning("This student number is already registered.");
                return;
            }
            if (userDAO.emailExists(email)) {
                showWarning("An account with this email already exists.");
                return;
            }
            if (userDAO.register(number, name, email, password)) {
                JOptionPane.showMessageDialog(this,
                        "Account created successfully. You can now log in.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                new LoginFrame().setVisible(true);
                dispose();
            } else {
                showError("Account could not be created. Please try again.");
            }
        } catch (SQLException ex) {
            showError("Could not connect to the database. Please try again later.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }
}
