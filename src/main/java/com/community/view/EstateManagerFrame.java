package com.community.view;

import com.community.model.Complaint;
import com.community.service.ComplaintService;
import com.community.util.ActionAuditLogger;

import org.apache.log4j.Logger;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class EstateManagerFrame extends JFrame {
    private final ActionAuditLogger auditLogger;
    private static final Logger logger = Logger.getLogger(EstateManagerFrame.class);
    private final ComplaintService complaintService;
    private JTable complaintsTable;
    private DefaultTableModel tableModel;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    

    private JLabel totalComplaintsLabel;
    private JLabel pendingComplaintsLabel;
    private JLabel inProgressComplaintsLabel;
    private JLabel resolvedComplaintsLabel;


    // Column indices for easy reference
    private static final int COL_COMPLAINT = 0;
    private static final int COL_DATE = 1;
    private static final int COL_BLOCK = 2;
    private static final int COL_DOOR = 3;
    private static final int COL_SUBJECT = 4;
    private static final int COL_SUMMARY = 5;
    private static final int COL_STATUS = 6;
    private static final int COL_ACTIONS = 7;


    public EstateManagerFrame(ActionAuditLogger auditLogger) {
        this.auditLogger = auditLogger;
        this.complaintService = new ComplaintService();
        
        setTitle("Estate Manager Dashboard");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadAllComplaints();

        auditLogger.logAction("ESTATE_MANAGER_SCREEN", "SCREEN_OPEN", 
            "Estate Manager dashboard opened");
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Complaints Table
        String[] columnNames = {"Complaint Id", "Date", "Block", "Door", "Subject", "Summary", "Status", "Actions"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == COL_STATUS || column == COL_ACTIONS;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };

        complaintsTable = new JTable(tableModel);
        customizeTable();
        
        // Control Panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        //JButton partitionButton = new JButton("Partition Complaints");
        JComboBox<String> filterBox = new JComboBox<>(new String[]{
            "All Complaints", "Pending", "In_Progress", "Resolved"
        });

        refreshButton.addActionListener(e -> loadAllComplaints());
        //partitionButton.addActionListener(e -> initiatePartitionProcess());
        filterBox.addActionListener(e -> filterComplaints((String)filterBox.getSelectedItem()));

        controlPanel.add(refreshButton);
        //controlPanel.add(partitionButton);
        controlPanel.add(new JLabel("Filter:"));
        controlPanel.add(filterBox);

        // Add components to main panel
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(complaintsTable), BorderLayout.CENTER);

        // Status panel at the bottom
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBorder(BorderFactory.createEtchedBorder());
        totalComplaintsLabel = new JLabel("Total: 0");
        pendingComplaintsLabel = new JLabel("Pending: 0");
        inProgressComplaintsLabel = new JLabel("In Progress: 0");
        resolvedComplaintsLabel = new JLabel("Resolved: 0");

        statusPanel.add(totalComplaintsLabel);
        statusPanel.add(pendingComplaintsLabel);
        statusPanel.add(inProgressComplaintsLabel);
        statusPanel.add(resolvedComplaintsLabel);
        
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        statusPanel.add(new JLabel("Total Complaints: 0"));
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void customizeTable() {
        // Set column widths
        int[] columnWidths = {150, 150, 60, 60, 100, 400, 100, 120};
        for (int i = 0; i < columnWidths.length; i++) {
            complaintsTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }

        // Custom renderers
        complaintsTable.getColumnModel().getColumn(COL_STATUS).setCellRenderer(new StatusCellRenderer());
        complaintsTable.getColumnModel().getColumn(COL_ACTIONS).setCellRenderer(new ActionButtonRenderer());
        complaintsTable.getColumnModel().getColumn(COL_ACTIONS).setCellEditor(new ActionButtonEditor(new JCheckBox()));

        // Table properties
        complaintsTable.setRowHeight(30);
        complaintsTable.getTableHeader().setReorderingAllowed(false);
        complaintsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void loadAllComplaints() {
        try {
            // Clear existing table data
            tableModel.setRowCount(0);
            
            // Get all complaints
            List<Complaint> complaints = complaintService.getAllComplaints(false);
            
            // Add complaints to table
            for (Complaint complaint : complaints) {
                Object[] rowData = {
                    complaint.getComplaintId(),
                    DATE_FORMAT.format(complaint.getDate()),
                    String.valueOf(complaint.getApartment().getBlock()),
                    String.format("%02d", complaint.getApartment().getDoorNumber()),
                    complaint.getSubject().toString(),
                    complaint.getSummary(),
                    complaint.getStatus().toString(),
                    "Update Status" // Action button text
                };
                tableModel.addRow(rowData);
            }

            // Update status panel
            updateStatusPanel(complaints);
            
            logger.info("Loaded " + complaints.size() + " complaints");
            
        } catch (Exception e) {
            logger.error("Error loading complaints: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                "Error loading complaints: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filterComplaints(String filter) {
        try {
            List<Complaint> complaints = complaintService.getAllComplaints();
            tableModel.setRowCount(0);
            
            for (Complaint complaint : complaints) {
                if (filter.equals("All Complaints") || 
                    complaint.getStatus().toString().equalsIgnoreCase(filter)) {
                    
                    Object[] rowData = {
                        complaint.getComplaintId(),
                        DATE_FORMAT.format(complaint.getDate()),
                        String.valueOf(complaint.getApartment().getBlock()),
                        String.format("%02d", complaint.getApartment().getDoorNumber()),
                        complaint.getSubject().toString(),
                        complaint.getSummary(),
                        complaint.getStatus().toString(),
                        "Update Status"
                    };
                    tableModel.addRow(rowData);
                } else {
                    System.out.println("Filter [" + filter +"] mismatch with complaint status ["  + complaint.getStatus().toString() + "]");
                }
            }
            
            updateStatusPanel(complaints);
            
        } catch (Exception e) {
            logger.error("Error filtering complaints: " + e.getMessage());
        }
    }

    private void updateStatusPanel(List<Complaint> complaints) {
        int total = complaints.size();
        int pending = 0;
        int inProgress = 0;
        int resolved = 0;

        for (Complaint complaint : complaints) {
            switch (complaint.getStatus()) {
                case PENDING:
                    pending++;
                    break;
                case IN_PROGRESS:
                    inProgress++;
                    break;
                case RESOLVED:
                    resolved++;
                    break;
            }
        }

        totalComplaintsLabel.setText("Total: " + total);
        pendingComplaintsLabel.setText("Pending: " + pending);
        inProgressComplaintsLabel.setText("In Progress: " + inProgress);
        resolvedComplaintsLabel.setText("Resolved: " + resolved);
    }

    private void initiatePartitionProcess() {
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

    // Custom renderer for Status column
    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, 
            int row, int column) {
            
            Component c = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);
            
            String status = (String) value;
            switch (status) {
                case "RESOLVED":
                    setForeground(new Color(0, 128, 0)); // Dark green
                    break;
                case "IN_PROGRESS":
                    setForeground(new Color(255, 128, 0)); // Orange
                    break;
                case "PENDING":
                    setForeground(new Color(204, 0, 0)); // Dark red
                    break;
            }
            
            return c;
        }
    }

    // Custom renderer for Action button column
    private class ActionButtonRenderer extends JButton implements TableCellRenderer {
        public ActionButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, 
            int row, int column) {
            
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // Custom editor for Action button column
    private class ActionButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;

        public ActionButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(
            JTable table, Object value, boolean isSelected, int row, int column) {
            
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                // Get the current row's status
                int row = complaintsTable.getSelectedRow();
                String currentStatus = (String) tableModel.getValueAt(row, COL_STATUS);
                
                // Show status update dialog
                String[] options = {"PENDING", "IN_PROGRESS", "RESOLVED"};
                String newStatus = (String) JOptionPane.showInputDialog(
                    EstateManagerFrame.this,
                    "Select new status:",
                    "Update Complaint Status",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    currentStatus
                );

                if (newStatus != null && !newStatus.equals(currentStatus)) {
                    try {
                        // Update the complaint status
                        //String block = (String) tableModel.getValueAt(row, COL_BLOCK);
                        //String door = (String) tableModel.getValueAt(row, COL_DOOR);
                        //String apartmentId = block + door;
                        String complaintId = (String) tableModel.getValueAt(row, COL_COMPLAINT);
                        complaintService.updateComplaintStatus(
                            //apartmentId,
                            complaintId,
                            Complaint.Status.valueOf(newStatus)
                        );
                        auditLogger.logAction("COMPLAINT_UPDATE", "STATUS_CHANGE",
                        String.format("Complaint %s updated to %s", complaintId, newStatus));
                        
                        // Update the table
                        tableModel.setValueAt(newStatus, row, COL_STATUS);
                        logger.info("Updated complaint status for " + complaintId + 
                                  " to " + newStatus);
                        
                    } catch (Exception e) {
                        logger.error("Error updating complaint status: " + e.getMessage());
                        JOptionPane.showMessageDialog(
                            EstateManagerFrame.this,
                            "Error updating status: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    @Override
    public void dispose() {
        auditLogger.logAction("ESTATE_MANAGER_SCREEN", "SCREEN_CLOSE", 
            "Estate Manager dashboard closed");
        super.dispose();
    }
}

