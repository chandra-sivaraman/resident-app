package com.community.service;
import com.google.common.base.Preconditions;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.log4j.Logger;
import com.community.model.Complaint;
import com.community.model.Resident;
import com.community.security.EncryptionUtil;
import com.community.model.Apartment;

public class ComplaintService {
    private final EncryptionUtil encryptionUtil;
    private static final Logger logger = Logger.getLogger(ComplaintService.class);
    private static final String MAIN_COMPLAINT_FILE = "complaints/storage/main_complaints.txt";
    private List<Complaint> complaints;
    private final FileStorageService fileStorage;


    public ComplaintService() {
        this.encryptionUtil = new EncryptionUtil();
        this.fileStorage = new FileStorageService();
        this.complaints = fileStorage.loadAllComplaints();
    }

    public void addComplaint(Complaint complaint) {
        Preconditions.checkNotNull(complaint, 
            "Complaint must not be null");
        Preconditions.checkNotNull(complaint.getResident(), 
            "Complaint resident must not be null");
        Preconditions.checkNotNull(complaint.getApartment(), 
            "Complaint apartment must not be null");

        complaints.add(complaint);
        saveComplaint(complaint);
        logger.info("New complaint added: " + complaint.getComplaintId());
    }

    public List<Complaint> getComplaintsByResident(Resident resident) {
        return complaints.stream()
                .filter(c -> c.getResident().equals(resident))
                .collect(Collectors.toList());
    }

    public List<Complaint> getComplaintsByResident(String userId) {
        List<Complaint> userComplaints = new ArrayList<>();
        
        try {
            userComplaints = complaints.stream()
                .filter(c -> c.getResident().getName().equals(userId))
                .collect(Collectors.toList());
            
            logger.info("Retrieved " + userComplaints.size() + 
                       " complaints for user: " + userId);
        } catch (Exception e) {
            logger.error("Error retrieving complaints: " + e.getMessage());
        }
        
        return userComplaints;
    }

    public List<Complaint> getAllComplaints() {
        return new ArrayList<>(complaints);
    }

    public List<Complaint> getAllComplaints(boolean cache) {
        if(cache){
            return new ArrayList<>(complaints);
        }
        return fileStorage.loadAllComplaints();
    }

    public void updateComplaintStatus(String complaintId, Complaint.Status newStatus) {
        try {
            Preconditions.checkNotNull(complaintId, 
            "Complaint ID cannot be null");
            Preconditions.checkNotNull(newStatus, 
            "New status cannot be null");
            System.out.println("Search complaint: " + complaintId);
            // Find the complaint in memory
            Optional<Complaint> complaintOpt = complaints.stream()
                .filter(c -> c.getComplaintId().equals(complaintId))
                .findFirst();

            if (!complaintOpt.isPresent()) {
                logger.error("Complaint not found with ID: " + complaintId);
                throw new IllegalArgumentException("Complaint not found");
            }

            Complaint complaint = complaintOpt.get();
            Complaint.Status oldStatus = complaint.getStatus();
            
            // Update status in memory
            complaint.setStatus(newStatus);

            System.out.println("Update complaint in file");
            // Update in file storage
            boolean updated = fileStorage.updateComplaint(complaint);
            
            if (!updated) {
                // Rollback memory change if file update failed
                complaint.setStatus(oldStatus);
                throw new RuntimeException("Failed to update complaint status in storage");
            }

            logger.info(String.format("Updated complaint %s status from %s to %s", 
                complaintId, oldStatus, newStatus));

        } catch(IllegalArgumentException iae){
            throw iae;
        } 
        catch (Exception e) {
            logger.error("Error updating complaint status: " + e.getMessage());
            throw new RuntimeException("Failed to update complaint status", e);
        }
    }
    
    /**
    public void updateComplaintStatus(String complaintId, Complaint.Status newStatus) {
        complaints.stream()
                .filter(c -> c.getComplaintId().equals(complaintId))
                .findFirst()
                .ifPresent(c -> {
                    c.setStatus(newStatus);
                    saveComplaint(c);
                    logger.info("Complaint status updated: " + complaintId);
                });
    }
    */

    public List<Apartment> getResidentApartments(String userId) {
        List<Apartment> apartments = new ArrayList<>();
        
        // Add the primary apartment
        char block = userId.charAt(0);
        int doorNumber = Integer.parseInt(userId.substring(1));
        apartments.add(new Apartment(block, doorNumber));

        // Here you would typically load additional apartments from your storage
        // For now, we'll just return the primary apartment
        
        return apartments;
    }

    private void saveComplaint(Complaint complaint) {
        /*
        try (PrintWriter writer = new PrintWriter(new FileWriter(MAIN_COMPLAINT_FILE, true))) {
            writer.println(convertComplaintToString(complaint));
        } catch (IOException e) {
            logger.error("Error saving complaint: " + e.getMessage());
        }
        */
        //try {
            // Encrypt sensitive data
            //String encryptedSummary = EncryptionUtil.encrypt(complaint.getSummary());
            //complaint.setSummary(encryptedSummary);
            
            // Save complaint
            Preconditions.checkNotNull(complaint, 
                "Cannot save null complaint at time: %s", 
                new java.util.Date());
            fileStorage.saveComplaint(complaint);
        //} catch (Exception e) {
        //    logger.error("Error saving complaint: " + e.getMessage());
        //}
    }

    private void loadComplaints() {
        try (BufferedReader reader = new BufferedReader(new FileReader(MAIN_COMPLAINT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Parse complaint from string and add to complaints list
                // Implementation details omitted for brevity
            }
        } catch (IOException e) {
            logger.error("Error loading complaints: " + e.getMessage());
        }
    }

    private String convertComplaintToString(Complaint complaint) {
        // Convert complaint object to string format for file storage
        // Implementation details omitted for brevity
        return complaint.toCOBOLFormat();
    }

    public void partitionComplaints() {
        fileStorage.partitionComplaints();
        logger.info("Complaints partitioned successfully");
    }
}
