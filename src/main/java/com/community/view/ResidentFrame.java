package com.community.view;

import javax.swing.*;
import java.awt.*;

import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import com.community.model.Complaint;
import com.community.model.Resident;
import com.community.service.ComplaintService;
import com.community.util.ActionAuditLogger;
import com.community.model.Apartment;
import org.apache.log4j.Logger;
import java.util.List;

public class ResidentFrame extends JFrame {
    private final ActionAuditLogger auditLogger;
    private static final Logger logger = Logger.getLogger(ResidentFrame.class);
    private final ComplaintService complaintService;
    private final String userId;
    private JComboBox<Apartment> apartmentComboBox;
    private JComboBox<Complaint.Subject> subjectComboBox;
    private JTextArea complaintTextArea;
    private JTable complaintsTable;
    private DefaultTableModel tableModel;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    

    public ResidentFrame(String userId, ActionAuditLogger auditLogger) {
        this.userId = userId;
        this.auditLogger = auditLogger;
        this.complaintService = new ComplaintService();
        
        setTitle("Resident Complaint Management");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadUserComplaints();

        auditLogger.logAction("RESIDENT_SCREEN", "SCREEN_OPEN", "Resident dashboard opened");
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Apartment Selection
        //apartmentComboBox = new JComboBox<>(this.userId);
        // Apartment Selection
        apartmentComboBox = new JComboBox();
        populateApartments();
        // Add user's apartments
        
        // Subject Selection
        subjectComboBox = new JComboBox<>(Complaint.Subject.values());
        
        // Complaint Text Area
        complaintTextArea = new JTextArea(5, 30);
        JScrollPane scrollPane = new JScrollPane(complaintTextArea);

        // Submit Button
        JButton submitButton = new JButton("Submit Complaint");
        submitButton.addActionListener(e -> submitComplaint());

        // Add components to form panel
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Apartment:"), gbc);
        gbc.gridx = 1;
        formPanel.add(apartmentComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        formPanel.add(subjectComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        formPanel.add(scrollPane, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        formPanel.add(submitButton, gbc);

        // Complaints Table
        String[] columnNames = {"Date", "Subject", "Summary", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        complaintsTable = new JTable(tableModel);
        
        // Set column widths
        complaintsTable.getColumnModel().getColumn(0).setPreferredWidth(150); // Date
        complaintsTable.getColumnModel().getColumn(1).setPreferredWidth(100); // Subject
        complaintsTable.getColumnModel().getColumn(2).setPreferredWidth(300); // Summary
        complaintsTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Status

        JScrollPane tableScrollPane = new JScrollPane(complaintsTable);

        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void submitComplaint() {
        Apartment selectedApartment = (Apartment) apartmentComboBox.getSelectedItem();
        Complaint.Subject selectedSubject = (Complaint.Subject) subjectComboBox.getSelectedItem();
        String summary = complaintTextArea.getText().trim();

        if (summary.isEmpty()) {
            auditLogger.logError("COMPLAINT_FORM", "Empty complaint summary");
            JOptionPane.showMessageDialog(this, 
                "Please enter complaint description",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Create and save complaint
        Resident resident = new Resident(userId, ""); // This should be loaded from storage
        resident.addApartment(selectedApartment);
        Complaint complaint = new Complaint(summary, selectedSubject, resident, selectedApartment);
        complaintService.addComplaint(complaint);

        // Audit logging
        auditLogger.logFormSubmit("COMPLAINT_FORM", 
        String.format("Complaint submitted for %s, Subject: %s", 
            selectedApartment.getApartmentId(), selectedSubject));


        // Clear form and refresh table
        complaintTextArea.setText("");
        // Refresh table
        refreshComplaintsList();
            
        JOptionPane.showMessageDialog(this,
            "Complaint submitted successfully",
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
        
        logger.info("New complaint submitted for apartment: " + 
                   selectedApartment.getApartmentId());
        
    
    }

    private void loadUserComplaints() {
        try {
            // Clear existing table data
            tableModel.setRowCount(0);
            
            // Get complaints for current user
            List<Complaint> complaints = complaintService.getComplaintsByResident(userId);
            
            // Add complaints to table
            for (Complaint complaint : complaints) {
                Object[] rowData = {
                    DATE_FORMAT.format(complaint.getDate()),
                    complaint.getSubject().toString(),
                    complaint.getSummary(),
                    complaint.getStatus().toString()
                };
                tableModel.addRow(rowData);
            }

            // Update table UI
            complaintsTable.repaint();
            
            logger.info("Loaded " + complaints.size() + " complaints for user: " + userId);
            
        } catch (Exception e) {
            logger.error("Error loading complaints: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                "Error loading complaints: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // Add this method to be called after successfully adding a new complaint
    private void refreshComplaintsList() {
        loadUserComplaints();
    }

    private void populateApartments() {
        try {
            // Clear existing items
            apartmentComboBox.removeAllItems();

            // Add the primary apartment based on userId
            char block = userId.charAt(0);
            int doorNumber = Integer.parseInt(userId.substring(1));
            Apartment primaryApartment = new Apartment(block, doorNumber);
            apartmentComboBox.addItem(primaryApartment);

            // Get additional apartments for this resident if any
            List<Apartment> additionalApartments = complaintService.getResidentApartments(userId);
            for (Apartment apt : additionalApartments) {
                if (!apt.getApartmentId().equals(userId)) {
                    apartmentComboBox.addItem(apt);
                }
            }

        } catch (Exception e) {
            logger.error("Error populating apartments: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                "Error loading apartments: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // Add a custom renderer for the combo box to display apartments nicely
    private class ApartmentComboBoxRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            
            if (value instanceof Apartment) {
                Apartment apt = (Apartment) value;
                value = String.format("Block %c - %02d", apt.getBlock(), apt.getDoorNumber());
            }
            return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        }
    }

    // Set the custom renderer in initComponents()
    private void setComboBoxRenderers() {
        apartmentComboBox.setRenderer(new ApartmentComboBoxRenderer());
    }

    @Override
    public void dispose() {
        auditLogger.logAction("RESIDENT_SCREEN", "SCREEN_CLOSE", "Resident dashboard closed");
        super.dispose();
    }
}
