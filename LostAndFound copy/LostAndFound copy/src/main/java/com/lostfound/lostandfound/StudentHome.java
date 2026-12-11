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
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class StudentHome extends JFrame implements ActionListener {

    // (1) the logged-in student, received from LoginFrame
    private final User user;

    private JButton reportsButton;
    private JButton claimButton;
    private JButton myClaimsButton;
    private JButton logoutButton;
    private JButton searchButton;

    // (2) building the window
    public StudentHome(User user) {
        super("Lost & Found - Student");
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // NORTH: welcome message
        JLabel welcome = new JLabel("Welcome, " + user.getFullName(), SwingConstants.CENTER);
        welcome.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcome.setBorder(BorderFactory.createEmptyBorder(15, 20, 0, 20));
        add(welcome, BorderLayout.NORTH);

        // CENTER: one button per screen (4 rows, 1 column)
        JPanel buttons = new JPanel(new GridLayout(5, 1, 10, 10));
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));

        reportsButton = new JButton("My Reports (report lost / found items)");
        searchButton = new JButton("Search Items"); 
        claimButton = new JButton("Claim an Item");
        myClaimsButton = new JButton("My Claims");
        logoutButton = new JButton("Logout");

        reportsButton.addActionListener(this);
        searchButton.addActionListener(this);  
        claimButton.addActionListener(this);
        myClaimsButton.addActionListener(this);
        logoutButton.addActionListener(this);

        buttons.add(reportsButton);
        buttons.add(searchButton);  
        buttons.add(claimButton);
        buttons.add(myClaimsButton);
        buttons.add(logoutButton);
        add(buttons, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    // (3) what each button does
    @Override
    public void actionPerformed(ActionEvent e) {
        long id = user.getStudentId();   // passed to every screen so it knows who is using it

        if (e.getSource() == reportsButton) {
            new ItemsFrame(id).setVisible(true);          // Student 1
        } else if (e.getSource() == searchButton) {
            new SearchFrame(id).setVisible(true);           // Student 2
        }  else if (e.getSource() == claimButton) {
            new ClaimFrame(id).setVisible(true);          // Student 3
        } else if (e.getSource() == myClaimsButton) {
            new MyClaimsFrame(id).setVisible(true);       // Student 3
        } else if (e.getSource() == logoutButton) {
            logout();
        }
    }

    // (4) logout: close every open window, then return to login
    private void logout() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            for (Window w : Window.getWindows()) {
                w.dispose();
            }
            new LoginFrame().setVisible(true);
        }
    }
}