package com.community.model;

import junit.framework.TestCase;
import java.util.Date;

public class ComplaintTest extends TestCase {
    private Resident resident;
    private Apartment apartment;
    private Complaint complaint;
    private static final String TEST_SUMMARY = "Test complaint";

    public ComplaintTest(String name) {
        super(name);
    }

    protected void setUp() throws Exception {
        super.setUp();
        resident = new Resident("Test User", "1234567890");
        apartment = new Apartment('A', 1);
        complaint = new Complaint(
            TEST_SUMMARY, 
            Complaint.Subject.PLUMBING, 
            resident, 
            apartment
        );
    }

    protected void tearDown() throws Exception {
        super.tearDown();
        resident = null;
        apartment = null;
        complaint = null;
    }

    public void testComplaintCreation() {
        assertNotNull("Complaint ID should not be null", 
            complaint.getComplaintId());
        assertTrue("Complaint ID should start with CMP", 
            complaint.getComplaintId().startsWith("CMP"));
        assertEquals("Summary should match", 
            TEST_SUMMARY, complaint.getSummary());
        assertEquals("Subject should match", 
            Complaint.Subject.PLUMBING, complaint.getSubject());
        assertEquals("Initial status should be PENDING", 
            Complaint.Status.PENDING, complaint.getStatus());
        assertSame("Resident should match", 
            resident, complaint.getResident());
        assertSame("Apartment should match", 
            apartment, complaint.getApartment());
    }

    public void testComplaintIdGeneration() {
        String firstId = complaint.getComplaintId();
        // Wait a millisecond to ensure different timestamp
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            // Ignore
        }
        Complaint secondComplaint = new Complaint(
            "Another complaint",
            Complaint.Subject.ELECTRICAL,
            resident,
            apartment
        );
        String secondId = secondComplaint.getComplaintId();
        
        assertTrue("Complaint IDs should be unique",
            !firstId.equals(secondId));
    }

    public void testStatusUpdate() {
        complaint.setStatus(Complaint.Status.IN_PROGRESS);
        assertEquals("Status should be updated",
            Complaint.Status.IN_PROGRESS, complaint.getStatus());
        
        complaint.setStatus(Complaint.Status.RESOLVED);
        assertEquals("Status should be updated",
            Complaint.Status.RESOLVED, complaint.getStatus());
    }

    public void testCOBOLFormat() {
        String cobolRecord = complaint.toCOBOLFormat();
        
        // Verify record length
        assertEquals("COBOL record should be 150 characters", 
            150, cobolRecord.length());
        
        // Verify field contents
        assertTrue("Should contain complaint ID",
            cobolRecord.startsWith(complaint.getComplaintId()));
        assertTrue("Should contain summary",
            cobolRecord.contains(complaint.getSummary()));
        assertTrue("Should contain subject",
            cobolRecord.contains(complaint.getSubject().toString()));
        assertTrue("Should contain status",
            cobolRecord.contains(complaint.getStatus().toString()));
    }

    public void testFromCOBOLFormat() {
        String cobolRecord = complaint.toCOBOLFormat();
        Complaint parsedComplaint = Complaint.fromCOBOLFormat(cobolRecord);
        
        assertEquals("Complaint ID should match",
            complaint.getComplaintId(), parsedComplaint.getComplaintId());
        assertEquals("Summary should match",
            complaint.getSummary(), parsedComplaint.getSummary());
        assertEquals("Subject should match",
            complaint.getSubject(), parsedComplaint.getSubject());
        assertEquals("Status should match",
            complaint.getStatus(), parsedComplaint.getStatus());
        assertEquals("Apartment ID should match",
            complaint.getApartment().getApartmentId(), 
            parsedComplaint.getApartment().getApartmentId());
    }

    public void testInvalidCOBOLFormat() {
        try {
            Complaint.fromCOBOLFormat("Invalid COBOL record");
            fail("Should throw IllegalArgumentException for invalid COBOL record");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    public void testLongSummary() {
        // Create a summary longer than 50 characters
        StringBuffer longSummary = new StringBuffer();
        for (int i = 0; i < 60; i++) {
            longSummary.append('A');
        }
        
        Complaint longComplaint = new Complaint(
            longSummary.toString(),
            Complaint.Subject.PLUMBING,
            resident,
            apartment
        );

        String cobolRecord = longComplaint.toCOBOLFormat();
        Complaint parsedComplaint = Complaint.fromCOBOLFormat(cobolRecord);
        
        // Verify summary was truncated to 50 characters
        assertEquals("Summary should be truncated",
            50, parsedComplaint.getSummary().length());
    }

    public void testAllSubjects() {
        // Test complaint creation with each subject type
        Complaint.Subject[] subjects = Complaint.Subject.values();
        for (int i = 0; i < subjects.length; i++) {
            Complaint subjectComplaint = new Complaint(
                TEST_SUMMARY,
                subjects[i],
                resident,
                apartment
            );
            assertEquals("Subject should match",
                subjects[i], subjectComplaint.getSubject());
        }
    }

    // Test suite method
    public static junit.framework.Test suite() {
        return new junit.framework.TestSuite(ComplaintTest.class);
    }

    // Main method to run tests
    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }
}
