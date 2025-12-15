package com.community.view;

import javax.swing.*;

import com.community.util.ActionAuditLogger;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private JTextField userIdField;
    private JButton loginButton;
    private ActionAuditLogger auditLogger;


    public LoginFrame() {
        auditLogger = new ActionAuditLogger("SYSTEM"); // Default logger before login
        setTitle("Community Complaint System - Login");
        setSize(300, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        userIdField = new JTextField(10);
        loginButton = new JButton("Login");

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(5, 5, 5, 5);
        panel.add(new JLabel("User ID:"), gbc);

        gbc.gridx = 1;
        panel.add(userIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        //loginButton.addActionListener(e -> handleLogin());
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        add(panel);
    }

    private void handleLogin() {
        String userId = userIdField.getText().trim().toUpperCase();
        try {
            /*
            if (userId.length() != 6 && !isValidResidentId(userId)) {
                auditLogger.logError("LOGIN", "Invalid user ID format: " + userId);
                JOptionPane.showMessageDialog(this, "Invalid User ID format");
                return;
            }
            */

            // Create new logger with actual user ID
            auditLogger = new ActionAuditLogger(userId);
            auditLogger.logButtonClick("LOGIN_BUTTON", "LOGIN_SCREEN");

            if (userId.equals("EMUSR")) {
                auditLogger.logLogin();
                new EstateManagerFrame(auditLogger).setVisible(true);
            } /**else if (userId.equals("ITUSR")) {
                auditLogger.logLogin();
                new ITAdminFrame(auditLogger).setVisible(true);
            }*/ else if (isValidResidentId(userId)) {
                auditLogger.logLogin();
                new ResidentFrame(userId, auditLogger).setVisible(true);
            } else {
                auditLogger.logError("LOGIN", "Invalid credentials: " + userId);
                JOptionPane.showMessageDialog(this, "Invalid User ID");
                return;
            }

            this.dispose();

        } catch (Exception e) {
            auditLogger.logError("LOGIN", "Login error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error during login: " + e.getMessage());
        }

        /** 

        // Check for admin users first
        if (userId.equals("EMUSR")) {
            new EstateManagerFrame().setVisible(true);
            this.dispose();
            return;
        }

        if (userId.equals("ITUSR")) {
            new ITAdminFrame().setVisible(true);
            this.dispose();
            return;
        }

        // Check for resident ID format
        if (isValidResidentId(userId)) {
            new ResidentFrame(userId).setVisible(true);
            this.dispose();
            return;
        }

        // If we get here, the ID was invalid
        JOptionPane.showMessageDialog(this, 
            "Invalid User ID. Please enter EMUSR, ITUSR, or a valid apartment ID (e.g., A01)",
            "Invalid Login",
            JOptionPane.ERROR_MESSAGE);
        */
    }

    private boolean isValidResidentId(String userId) {
        // Must be exactly 3 characters
        if (userId.length() != 3) return false;

        // First character must be a block letter (A-X)
        char block = userId.charAt(0);
        if (block < 'A' || block > 'X') return false;

        try {
            // Last two characters must be a number between 1 and 24
            String doorStr = userId.substring(1);
            int doorNum = Integer.parseInt(doorStr);
            return doorNum >= 1 && doorNum <= 24;
        } catch (NumberFormatException e) {
            return false;
        }
    }   
}
