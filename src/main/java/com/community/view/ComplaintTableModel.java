package com.community.view;

import javax.swing.table.AbstractTableModel;

import com.community.model.Complaint;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.ArrayList;

public class ComplaintTableModel extends AbstractTableModel {
    private final List<Complaint> complaints;
    private final String[] columnNames = {
        "Date", "Block", "Door", "Subject", "Summary", "Status"
    };
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public ComplaintTableModel(List<Complaint> complaints) {
        this.complaints = new ArrayList<>(complaints);
    }

    @Override
    public int getRowCount() {
        return complaints.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Complaint complaint = complaints.get(rowIndex);
        
        switch (columnIndex) {
            case 0: return dateFormat.format(complaint.getDate());
            case 1: return complaint.getApartment().getBlock();
            case 2: return complaint.getApartment().getDoorNumber();
            case 3: return complaint.getSubject();
            case 4: return complaint.getSummary();
            case 5: return complaint.getStatus();
            default: return null;
        }
    }

    public void updateData(List<Complaint> newComplaints) {
        complaints.clear();
        complaints.addAll(newComplaints);
        fireTableDataChanged();
    }

    public Complaint getComplaintAt(int row) {
        return complaints.get(row);
    }
}

