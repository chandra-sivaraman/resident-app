package com.community;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.community.view.LoginFrame;

public class ComplaintManagementSystem {
    public static void main(String[] args) {
        try {
            Class.forName("org.apache.log4j.Logger");
            System.out.println("log4j loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("Failed to load log4j: " + e.getMessage());
        }
        
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Start application
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}

