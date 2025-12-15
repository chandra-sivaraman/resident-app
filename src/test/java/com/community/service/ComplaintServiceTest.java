package com.community.service;

import junit.framework.TestCase;
import com.community.model.*;
import java.util.List;
import java.util.Vector;

public class ComplaintServiceTest extends TestCase {
    private ComplaintService complaintService;
    private Complaint testComplaint;
    private Resident resident;
    private Apartment apartment;
    private FileStorageService fileStorage;

    public ComplaintServiceTest(String name) {
        super(name);
    }

    protected void setUp() throws Exception {
        super.setUp();
        fileStorage = new FileStorageService();
        complaintService = new ComplaintService();
        
        resident = new Resident("Test User", "1234567890");
        apartment = new Apartment('A', 1);
        testComplaint = new Complaint(
            "Test complaint", 
            Complaint.Subject.ELECTRICAL, 
            resident, 
            apartment
        );
    }

    protected void tearDown() throws Exception {
        super.tearDown();
        complaintService = null;
        fileStorage = null;
        resident = null;
        apartment = null;
        testComplaint = null;
    }

    public void testAddComplaint() {
        complaintService.addComplaint(testComplaint);
        List<Complaint> complaints = complaintService.getAllComplaints();
        
        assertTrue("Complaints list should not be empty", 
            complaints.size() > 0);
        assertTrue("Complaints should contain test complaint",
            complaints.contains(testComplaint));
        
        // Verify complaint was saved to storage
        String complaintId = testComplaint.getComplaintId();
        assertNotNull("Complaint ID should not be null", complaintId);
    }

    public void testGetComplaintsByResident() {
        // Add multiple complaints
        complaintService.addComplaint(testComplaint);
        
        // Create another complaint for same resident
        Complaint secondComplaint = new Complaint(
            "Another test",
            Complaint.Subject.PLUMBING,
            resident,
            apartment
        );
        complaintService.addComplaint(secondComplaint);
        
        // Create complaint for different resident
        Resident otherResident = new Resident("Other User", "9876543210");
        Complaint otherComplaint = new Complaint(
            "Other complaint",
            Complaint.Subject.LIFT,
            otherResident,
            new Apartment('B', 2)
        );
        complaintService.addComplaint(otherComplaint);
        
        // Test getComplaintsByResident
        List<Complaint> residentComplaints = 
            complaintService.getComplaintsByResident(resident);
        
        assertEquals("Should have 2 complaints for test resident",
            2, residentComplaints.size());
        assertTrue("Should contain first complaint",
            residentComplaints.contains(testComplaint));
        assertTrue("Should contain second complaint",
            residentComplaints.contains(secondComplaint));
        assertTrue("Should not contain other resident's complaint",
            !residentComplaints.contains(otherComplaint));
    }

    public void testUpdateComplaintStatus() {
        complaintService.addComplaint(testComplaint);
        String complaintId = testComplaint.getComplaintId();
        
        // Update status
        complaintService.updateComplaintStatus(
            complaintId, 
            Complaint.Status.IN_PROGRESS
        );
        
        // Verify status update
        List<Complaint> complaints = complaintService.getAllComplaints();
        Complaint updatedComplaint = null;
        for (int i = 0; i < complaints.size(); i++) {
            Complaint c = (Complaint) complaints.get(i);
            if (c.getComplaintId().equals(complaintId)) {
                updatedComplaint = c;
                break;
            }
        }
        
        assertNotNull("Should find updated complaint", updatedComplaint);
        assertEquals("Status should be updated",
            Complaint.Status.IN_PROGRESS,
            updatedComplaint.getStatus());
    }

    public void testUpdateNonexistentComplaint() {
        try {
            complaintService.updateComplaintStatus(
                "nonexistent_id",
                Complaint.Status.IN_PROGRESS
            );
            fail("Should throw exception for nonexistent complaint");
        } catch (IllegalArgumentException e) {
            // Expected exception
            assertTrue(true);
        }
    }

    public void testGetResidentApartments() {
        List<Apartment> apartments = 
            complaintService.getResidentApartments("A01");
        
        assertNotNull("Apartments list should not be null", apartments);
        assertTrue("Should have at least one apartment",
            apartments.size() > 0);
        
        // Verify apartment details
        Apartment firstApt = (Apartment) apartments.get(0);
        assertEquals('A', firstApt.getBlock());
        assertEquals(1, firstApt.getDoorNumber());
    }

    public void testInvalidResidentId() {
        try {
            complaintService.getResidentApartments("invalid");
            fail("Should throw exception for invalid resident ID");
        } catch (Exception e) {
            // Expected exception
            assertTrue(true);
        }
    }

    public void testComplaintStorage() {
        // Add complaint
        complaintService.addComplaint(testComplaint);
        String complaintId = testComplaint.getComplaintId();
        
        // Create new service instance to force reload from storage
        ComplaintService newService = new ComplaintService();
        List<Complaint> loadedComplaints = newService.getAllComplaints();
        
        assertTrue("Should load complaints from storage",
            loadedComplaints.size() > 0);
        
        // Find our test complaint
        Complaint loadedComplaint = null;
        for (int i = 0; i < loadedComplaints.size(); i++) {
            Complaint c = (Complaint) loadedComplaints.get(i);
            if (c.getComplaintId().equals(complaintId)) {
                loadedComplaint = c;
                break;
            }
        }
        
        assertNotNull("Should find loaded complaint", loadedComplaint);
        assertEquals("Complaint details should match",
            testComplaint.getSummary(),
            loadedComplaint.getSummary());
    }

    public void testPartitionComplaints() {
        // Add multiple complaints
        complaintService.addComplaint(testComplaint);
        complaintService.addComplaint(new Complaint(
            "Second complaint",
            Complaint.Subject.PLUMBING,
            resident,
            apartment
        ));
        
        // Partition complaints
        complaintService.partitionComplaints();
        
        // Verify partitioned files exist
        String partitionFileName = "complaints/storage/" + 
            apartment.getApartmentId() + ".txt";
        java.io.File partitionFile = new java.io.File(partitionFileName);
        
        assertTrue("Partition file should exist",
            partitionFile.exists());
    }

    public void testAddNullComplaint() {
        try {
            complaintService.addComplaint(null);
            fail("Should throw NullPointerException");
        } catch (NullPointerException e) {
            assertTrue(e.getMessage().contains("Complaint must not be null"));
        }
    }

    // Test suite method
    public static junit.framework.Test suite() {
        return new junit.framework.TestSuite(ComplaintServiceTest.class);
    }

    // Main method to run tests
    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }
}



