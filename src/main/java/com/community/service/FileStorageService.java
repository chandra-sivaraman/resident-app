package com.community.service;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import org.apache.log4j.Logger;

import com.community.model.Apartment;
import com.community.model.Complaint;
import com.community.model.Resident;
import com.community.security.EncryptionUtil;
import com.community.util.Codec;

public class FileStorageService {
    private static final Logger logger = Logger.getLogger(FileStorageService.class);
    private static final String STORAGE_DIR = "complaints/storage/";
    private static final String MAIN_COMPLAINT_FILE = STORAGE_DIR + "main_complaints.txt";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final String TEMP_FILE = STORAGE_DIR + "temp_complaints.txt";

    private String storageDirectory;

    public FileStorageService() {
        initializeStorage();
    }

    public FileStorageService(String storageDirectory) {
        this.storageDirectory = storageDirectory;
        initializeStorage();
    }

    private void initializeStorage() {
        File storageDir;
        if(this.storageDirectory != null && !this.storageDirectory.isEmpty()) {
            storageDir = new File(this.storageDirectory);
        }else {
            storageDir= new File(STORAGE_DIR);
        }
        if (!storageDir.exists()) {
            logger.info("Creating storage directory: " + this.storageDirectory);
                
            storageDir.mkdirs();
        }
    }

    public void saveComplaint(Complaint complaint) {
        FileWriter fw = null;
        BufferedWriter bw = null;
        PrintWriter out = null;
        try {
            fw = new FileWriter(MAIN_COMPLAINT_FILE, true);
            bw = new BufferedWriter(fw);
            out = new PrintWriter(bw);
            out.println(convertComplaintToString(complaint, true));
        } catch (IOException e) {
            logger.error("Error saving complaint: " + e.getMessage());
        } finally {
            try {
                if (out != null) out.close();
                if (bw != null) bw.close();
                if (fw != null) fw.close();
            } catch (IOException e) {
                logger.error("Error closing file: " + e.getMessage());
            }
        }
    }

    /*
    public void saveComplaint(Complaint complaint) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MAIN_COMPLAINT_FILE, true))) {
            writer.println(convertComplaintToString(complaint));
            logger.info("Complaint saved: " + complaint.getComplaintId());
        } catch (IOException e) {
            logger.error("Error saving complaint: " + e.getMessage());
            throw new RuntimeException("Failed to save complaint", e);
        }
    }
    */

    public List<Complaint> loadAllComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(MAIN_COMPLAINT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                complaints.add(parseComplaintFromString(line));
            }
        } catch (IOException e) {
            logger.error("Error loading complaints: " + e.getMessage());
        }
        return complaints;
    }

    public void partitionComplaints() {
        List<Complaint> complaints = loadAllComplaints();
        
        // Group complaints by apartment and write to separate files
        complaints.forEach(complaint -> {
            String fileName = String.format("%s%c%02d.txt", 
                STORAGE_DIR,
                complaint.getApartment().getBlock(),
                complaint.getApartment().getDoorNumber());
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileName, true))) {
                writer.println(convertComplaintToString(complaint, false));
                logger.info("Complaint partitioned to file: " + fileName);
                Codec.write(complaint);
            } catch (IOException e) {
                logger.error("Error partitioning complaint: " + e.getMessage());
            }
        });
    }

    /*
    private String convertComplaintToString(Complaint complaint) {
        return String.join("|",
            complaint.getComplaintId(),
            DATE_FORMAT.format(complaint.getDate()),
            complaint.getSubject().toString(),
            complaint.getStatus().toString(),
            complaint.getSummary(),
            complaint.getResident().getName(),
            complaint.getResident().getPhoneNumber(),
            String.valueOf(complaint.getApartment().getBlock()),
            String.valueOf(complaint.getApartment().getDoorNumber())
        );
    }
    */

    private Complaint parseComplaintFromString(String line) {
        System.out.println("Parse Complaint:["+line+"]");
        Complaint complaint = new Complaint().fromCOBOLFormat(line);
        try{
            complaint.setSummary(EncryptionUtil.decrypt(complaint.getSummary()));
            System.out.println(complaint.getSummary());
        }catch(Exception e){
            logger.error("Error decrypting complaint: " + e.getMessage());
        }
        /* 
        String[] parts = line.split("\\|");
        
        // Create resident
        Resident resident = new Resident(parts[5], parts[6]);
        
        // Create apartment
        Apartment apartment = new Apartment(
            parts[7].charAt(0),
            Integer.parseInt(parts[8])
        );
        resident.addApartment(apartment);

        // Create complaint
        Complaint complaint = new Complaint(
            parts[4], // summary
            Complaint.Subject.valueOf(parts[2]), // subject
            resident,
            apartment
        );
        
        // Set additional fields
        complaint.setStatus(Complaint.Status.valueOf(parts[3]));
        */
        return complaint;

    }

    public boolean updateComplaint(Complaint complaint) {
        System.out.println("Update complaint: "+ complaint.getComplaintId());
        boolean updated = false;
        File inputFile = new File(MAIN_COMPLAINT_FILE);
        File tempFile = new File(TEMP_FILE);

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             PrintWriter writer = new PrintWriter(new FileWriter(tempFile))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    
                    if (!isValidCOBOLRecord(line)) {
                        logger.warn("Skipping invalid record: " + line);
                        continue;
                    }
                    System.out.println("FOUND: "+ line);
                    String lineComplaintId = extractField(line, 
                        COBOLFields.COMPLAINT_ID_START, 
                        COBOLFields.COMPLAINT_ID_LENGTH);
                    
                    if (lineComplaintId.equals(complaint.getComplaintId())) {
                        writer.println(convertComplaintToString(complaint, true));
                        updated = true;
                        logger.info("Updated complaint record: " + complaint.getComplaintId());
                    } else {
                        writer.println(line);
                    }
                }

            // Close resources before file operations
            reader.close();
            writer.close();

            // Replace the original file with the updated one
            if (!updated) {
                tempFile.delete();
                logger.warn("Complaint not found in file: " + complaint.getComplaintId());
                return false;
            }

            if (!inputFile.delete()) {
                logger.error("Could not delete original file");
                return false;
            }

            if (!tempFile.renameTo(inputFile)) {
                logger.error("Could not rename temp file");
                return false;
            }

            // Update partition files if they exist
            updatePartitionFile(complaint);

            logger.info("Successfully updated complaint: " + complaint.getComplaintId());
            return true;

        } catch (IOException e) {
            logger.error("Error updating complaint: " + e.getMessage());
            return false;
        } catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    private void updatePartitionFile(Complaint complaint) {
        String partitionFileName = String.format("%s%c%02d.txt", 
            STORAGE_DIR,
            complaint.getApartment().getBlock(),
            complaint.getApartment().getDoorNumber());

        File partitionFile = new File(partitionFileName);
        if (!partitionFile.exists()) {
            return; // No partition file to update
        }

        File tempFile = new File(partitionFileName + ".tmp");
        boolean updated = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(partitionFile));
             PrintWriter writer = new PrintWriter(new FileWriter(tempFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String lineComplaintId = extractComplaintId(line);
                if (lineComplaintId.equals(complaint.getComplaintId())) {
                    writer.println(convertComplaintToString(complaint, false));
                    updated = true;
                } else {
                    writer.println(line);
                }
            }

            // Close resources before file operations
            reader.close();
            writer.close();

            if (updated) {
                partitionFile.delete();
                tempFile.renameTo(partitionFile);
                logger.info("Updated complaint in partition file: " + partitionFileName);
            } else {
                tempFile.delete();
            }

        } catch (IOException e) {
            logger.error("Error updating partition file: " + e.getMessage());
        }
    }

    /**
     * Extracts complaint ID from a line using COBOL copybook format:
     * 01  COMPLAINT-RECORD.
     *     05  COMPLAINT-ID        PIC X(40).
     *     05  COMPLAINT-DATE      PIC X(20).
     *     05  COMPLAINT-SUMMARY   PIC X(50).
     *     05  COMPLAINT-SUBJECT   PIC X(10).
     *     05  COMPLAINT-STATUS    PIC X(15).
     *     05  COMPLAINT-RESIDENT  PIC X(10).
     *     05  COMPLAINT-APARTMENT PIC X(05).
     *
     * @param line The complaint record in COBOL copybook format
     * @return The complaint ID
     */
    private String extractComplaintId(String line) {
        try {
            // Verify line length matches COBOL record length (145 characters)
            if (line == null || line.length() != 150) {
                logger.error("Invalid record length. Expected 150, got " + 
                    (line == null ? "null" : line.length()));
                return "";
            }

            // Extract complaint ID (first 40 characters) and trim any trailing spaces
            String complaintId = line.substring(0, 40).trim();
            
            logger.debug("Extracted complaint ID: " + complaintId);
            return complaintId;

        } catch (Exception e) {
            logger.error("Error extracting complaint ID: " + e.getMessage());
            return "";
        }
    }

    private String getEncryptedSummary(String summary){
        String encryptedSummary = summary;
        try {
            // Encrypt sensitive data
            encryptedSummary = EncryptionUtil.encrypt(summary);
        } catch (Exception e) {
            logger.error("Error saving complaint: " + e.getMessage());
        }
        return encryptedSummary;
    }

    /**
     * Converts a complaint object to COBOL record format
     */
    private String convertComplaintToString(Complaint complaint, boolean encrypt) {
        StringBuilder record = new StringBuilder(COBOLFields.TOTAL_LENGTH);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        try {
            // COMPLAINT-ID
            record.append(String.format("%-" + COBOLFields.COMPLAINT_ID_LENGTH + "s", 
                complaint.getComplaintId()));

            // COMPLAINT-DATE
            record.append(String.format("%-" + COBOLFields.COMPLAINT_DATE_LENGTH + "s", 
                dateFormat.format(complaint.getDate())));

            // COMPLAINT-SUMMARY
            if(encrypt){
                record.append(String.format("%-" + COBOLFields.COMPLAINT_SUMMARY_LENGTH + "s", 
                truncateField(getEncryptedSummary(complaint.getSummary()), COBOLFields.COMPLAINT_SUMMARY_LENGTH)));
            }else{
                record.append(String.format("%-" + COBOLFields.COMPLAINT_SUMMARY_LENGTH + "s", 
                truncateField(complaint.getSummary(), COBOLFields.COMPLAINT_SUMMARY_LENGTH)));
            
            }

            // COMPLAINT-SUBJECT
            record.append(String.format("%-" + COBOLFields.COMPLAINT_SUBJECT_LENGTH + "s", 
                complaint.getSubject().toString()));

            // COMPLAINT-STATUS
            record.append(String.format("%-" + COBOLFields.COMPLAINT_STATUS_LENGTH + "s", 
                complaint.getStatus().toString()));

            // COMPLAINT-RESIDENT
            record.append(String.format("%-" + COBOLFields.COMPLAINT_RESIDENT_LENGTH + "s", 
                truncateField(complaint.getResident().getName(), COBOLFields.COMPLAINT_RESIDENT_LENGTH)));

            // COMPLAINT-APARTMENT
            record.append(String.format("%-" + COBOLFields.COMPLAINT_APARTMENT_LENGTH + "s", 
                complaint.getApartment().getApartmentId()));

            return record.toString();

        } catch (Exception e) {
            logger.error("Error converting complaint to COBOL format: " + e.getMessage());
            throw new RuntimeException("Failed to convert complaint to COBOL format", e);
        }
    }
     
    /**
     * Utility method to get field positions in COBOL record
     */
    private static class COBOLFields {
        static final int COMPLAINT_ID_START = 0;
        static final int COMPLAINT_ID_LENGTH = 40;
        static final int COMPLAINT_DATE_START = 40;
        static final int COMPLAINT_DATE_LENGTH = 20;
        static final int COMPLAINT_SUMMARY_START = 60;
        static final int COMPLAINT_SUMMARY_LENGTH = 50;
        static final int COMPLAINT_SUBJECT_START = 110;
        static final int COMPLAINT_SUBJECT_LENGTH = 10;
        static final int COMPLAINT_STATUS_START = 120;
        static final int COMPLAINT_STATUS_LENGTH = 15;
        static final int COMPLAINT_RESIDENT_START = 135;
        static final int COMPLAINT_RESIDENT_LENGTH = 10;
        static final int COMPLAINT_APARTMENT_START = 145;
        static final int COMPLAINT_APARTMENT_LENGTH = 5;
        static final int TOTAL_LENGTH = 150;
    }

    /**
     * Extracts any field from the COBOL record
     * @param line The COBOL record
     * @param start Starting position of the field
     * @param length Length of the field
     * @return The extracted field value
     */
    private String extractField(String line, int start, int length) {
        try {
            if (line == null || line.length() != COBOLFields.TOTAL_LENGTH) {
                throw new IllegalArgumentException("Invalid record length");
            }
            return line.substring(start, start + length).trim();
        } catch (Exception e) {
            logger.error("Error extracting field: " + e.getMessage());
            return "";
        }
    }

    /**
     * Truncates a field to specified length if necessary
     */
    private String truncateField(String field, int maxLength) {
        if (field == null) return String.format("%-" + maxLength + "s", "");
        return field.length() > maxLength ? field.substring(0, maxLength) : field;
    }

    /**
     * Validates if a record matches COBOL format
     */
    private boolean isValidCOBOLRecord(String record) {
        if (record == null || record.length() != COBOLFields.TOTAL_LENGTH) {
            logger.error("Invalid record length: " + 
                (record == null ? "null" : record.length()));
            return false;
        }
        
        // Additional validation could be added here
        // For example, checking if date format is valid, etc.
        
        return true;
    }

}
