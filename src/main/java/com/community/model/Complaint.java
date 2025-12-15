package com.community.model;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.google.common.base.Objects;

public class Complaint {
    public enum Subject {
        GYM, LIFT, ELECTRICAL, PLUMBING, CARPENTRY, WATER
    }

    public enum Status {
        PENDING, IN_PROGRESS, RESOLVED
    }

    private String complaintId;
    private Date date;
    private String summary;
    private Subject subject;
    private Status status;
    private Resident resident;
    private Apartment apartment;

    public Complaint(){}

    public Complaint(String summary, Subject subject, Resident resident, Apartment apartment) {
        this.complaintId = generateComplaintId();
        this.date = new Date();
        this.summary = summary;
        this.subject = subject;
        this.status = Status.PENDING;
        this.resident = resident;
        this.apartment = apartment;
    }

    private String generateComplaintId() {
        return "CMP" + System.currentTimeMillis();
    }

    // Getters and setters
    public String getComplaintId() { return complaintId; }
    public Date getDate() { return date; }
    public String getSummary() { return summary; }
    public Subject getSubject() { return subject; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Resident getResident() { return resident; }
    public Apartment getApartment() { return apartment; }

    // add toString() 
    /*
    @Override
    public String toString() {
        return "Complaint{" +
                "complaintId='" + complaintId + '\'' +
                ", date=" + date +
                ", summary='" + summary + '\'' +
                ", subject=" + subject +
                ", status=" + status +
                ", resident=" + resident +
                ", apartment=" + apartment +
                '}';
    }
    */

    public String toString(){
        return Objects.toStringHelper(this)
       .add("Complaint ID", this.complaintId)
       .add("Date", this.date)
       .add("Summary", this.summary)
       .add("Subject", this.subject)
       .add("Status", this.status)
       .add("Resident", this.resident)
       .add("Apartment", this.apartment)
       .toString();
    }

    /**
     * Returns the complaint data in COBOL Copybook format.
     * 
     * 01  COMPLAINT-RECORD.
     *     05  COMPLAINT-ID        PIC X(40).
     *     05  COMPLAINT-DATE      PIC X(20).
     *     05  COMPLAINT-SUMMARY   PIC X(50).
     *     05  COMPLAINT-SUBJECT   PIC X(10).
     *     05  COMPLAINT-STATUS    PIC X(15).
     *     05  COMPLAINT-RESIDENT  PIC X(10).
     *     05  COMPLAINT-APARTMENT PIC X(05).
     *
     * @return String formatted according to COBOL Copybook specification
     */
    
    public String toCOBOLFormat() {
        System.out.println("invoked toCobolFormat()");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder cobolRecord = new StringBuilder();

        // COMPLAINT-ID (40 chars)
        cobolRecord.append(String.format("%-40s", complaintId));

        // COMPLAINT-DATE (20 chars)
        cobolRecord.append(String.format("%-20s", dateFormat.format(date)));

        // COMPLAINT-SUMMARY (50 chars)
        cobolRecord.append(String.format("%-50s", 
            summary.length() > 50 ? summary.substring(0, 50) : summary));

        // COMPLAINT-SUBJECT (10 chars)
        cobolRecord.append(String.format("%-10s", subject.toString()));

        // COMPLAINT-STATUS (10 chars)
        cobolRecord.append(String.format("%-15s", status.toString()));

        // COMPLAINT-RESIDENT (10 chars)
        cobolRecord.append(String.format("%-10s", 
            resident.getName().length() > 10 ? 
            resident.getName().substring(0, 10) : 
            resident.getName()));

        // COMPLAINT-APARTMENT (5 chars)
        cobolRecord.append(String.format("%-5s", apartment.getApartmentId()));
        System.out.println(cobolRecord.toString());
        return cobolRecord.toString();
    }
    

    /**
     * Returns the COBOL Copybook definition as a string.
     * 
     * @return String containing the COBOL Copybook definition
     */
    public static String getCOBOLCopybook() {
        return "       01  COMPLAINT-RECORD.\n" +
               "           05  COMPLAINT-ID        PIC X(40).\n" +
               "           05  COMPLAINT-DATE      PIC X(20).\n" +
               "           05  COMPLAINT-SUMMARY   PIC X(50).\n" +
               "           05  COMPLAINT-SUBJECT   PIC X(10).\n" +
               "           05  COMPLAINT-STATUS    PIC X(15).\n" +
               "           05  COMPLAINT-RESIDENT  PIC X(10).\n" +
               "           05  COMPLAINT-APARTMENT PIC X(05).";
    }

    /**
     * Returns the total length of the COBOL record.
     * 
     * @return int total length of the COBOL record
     */
    public static int getCOBOLRecordLength() {
        return 40 + 20 + 50 + 10 + 15 + 10 + 5; // 145 characters total
    }

    /**
     * Validates if a string matches the expected COBOL record length
     * 
     * @param record The COBOL formatted string to validate
     * @return boolean indicating if the record length is valid
     */
    public static boolean isValidCOBOLRecord(String record) {
        return record != null && record.length() == getCOBOLRecordLength();
    }

    /**
     * Creates a Complaint object from a COBOL formatted string
     * 
     * @param cobolRecord The COBOL formatted string
     * @return Complaint object
     * @throws IllegalArgumentException if record format is invalid
     */
    public static Complaint fromCOBOLFormat(String cobolRecord) {
        if (!isValidCOBOLRecord(cobolRecord)) {
            throw new IllegalArgumentException("Invalid COBOL record format");
        }

        try {
            int pos = 0;
            String complaintId = cobolRecord.substring(pos, pos += 40).trim();
            String dateStr = cobolRecord.substring(pos, pos += 20).trim();
            String summary = cobolRecord.substring(pos, pos += 50).trim();
            String subjectStr = cobolRecord.substring(pos, pos += 10).trim();
            String statusStr = cobolRecord.substring(pos, pos += 15).trim();
            String residentName = cobolRecord.substring(pos, pos += 10).trim();
            String apartmentId = cobolRecord.substring(pos, pos += 5).trim();

            // Parse date
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = dateFormat.parse(dateStr);

            // Create apartment
            char block = apartmentId.charAt(0);
            int doorNumber = Integer.parseInt(apartmentId.substring(1));
            Apartment apartment = new Apartment(block, doorNumber);

            // Create resident
            Resident resident = new Resident(residentName, ""); // Phone number not included in COBOL format

            // Create complaint
            Complaint complaint = new Complaint(summary, 
                Subject.valueOf(subjectStr), 
                resident, 
                apartment);
            
            // Set additional fields
            complaint.complaintId = complaintId;
            complaint.date = date;
            complaint.status = Status.valueOf(statusStr);

            return complaint;
        } catch (Exception e) {
            throw new IllegalArgumentException("Error parsing COBOL record: " + e.getMessage());
        }
    }

    public void setSummary(String encryptedSummary) {
        this.summary = encryptedSummary;
    }
}
