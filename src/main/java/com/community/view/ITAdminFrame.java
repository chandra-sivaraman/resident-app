package com.community.view;

import javax.swing.*;

import org.apache.log4j.Logger;

import com.community.service.ComplaintService;
import com.community.util.ActionAuditLogger;

import java.awt.*;
import java.io.File;

public class ITAdminFrame extends JFrame {
    
    private final ActionAuditLogger auditLogger;
    private static final Logger logger = Logger.getLogger(ITAdminFrame.class);
    
    private final ComplaintService complaintService;
    private JTextArea storageInfoArea;

    public ITAdminFrame(ActionAuditLogger auditLogger) {
        this.auditLogger = auditLogger;
        this.complaintService = new ComplaintService();
        
        setTitle("IT Administrator Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // TODO: commenting for testing. uncomment later
        //initComponents();
        //updateStorageInfo();
        auditLogger.logAction("IT_ADMIN_SCREEN", "SCREEN_OPEN", 
            "IT Admin dashboard opened");
    }

    /**
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Storage Information Panel
        storageInfoArea = new JTextArea();
        storageInfoArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(storageInfoArea);

        // Control Panel
        JPanel controlPanel = new JPanel();
        JButton refreshButton = new JButton("Refresh Storage Info");
        JButton partitionButton = new JButton("Partition Complaints");

        refreshButton.addActionListener(e -> updateStorageInfo());
        partitionButton.addActionListener(e -> partitionComplaints());

        controlPanel.add(refreshButton);
        controlPanel.add(partitionButton);

        mainPanel.add(controlPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void updateStorageInfo() {
        StringBuilder info = new StringBuilder();
        info.append("Storage Information:\n\n");

        File storageDir = new File("complaints/storage/");
        if (storageDir.exists()) {
            File[] files = storageDir.listFiles();
            if (files != null) {
                info.append("Total Files: ").append(files.length).append("\n\n");
                for (File file : files) {
                    info.append(String.format("File: %s, Size: %d bytes\n", 
                        file.getName(), file.length()));
                }
            }
        }

        storageInfoArea.setText(info.toString());
        auditLogger.logAction("STORAGE_INFO", "REFRESH", 
                "Storage information updated");
    }

    private void partitionComplaints() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to partition all complaints?",
            "Confirm Partition",
            JOptionPane.YES_NO_OPTION);
            
        if (choice == JOptionPane.YES_OPTION) {
            try {
                complaintService.partitionComplaints();
                JOptionPane.showMessageDialog(this,
                    "Complaints partitioned successfully",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                auditLogger.logAction("PARTITION", "COMPLETED", "Partition completed successfully");
            
                logger.info("Complaints partitioned successfully");
            } catch (Exception e) {
                logger.error("Error partitioning complaints: " + e.getMessage());
                JOptionPane.showMessageDialog(this,
                    "Error partitioning complaints: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void dispose() {
        auditLogger.logAction("IT_ADMIN_SCREEN", "SCREEN_CLOSE", 
            "IT Admin dashboard closed");
        super.dispose();
    }
    */
}