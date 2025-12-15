package com.community.service;

import junit.framework.TestCase;
import com.community.model.*;
import java.io.File;
import java.util.List;
import java.util.Vector;

public class FileStorageServiceTest extends TestCase {
    private FileStorageService storageService;
    private Complaint testComplaint;
    private File storageDir;
    private static final String TEST_STORAGE_DIR = "test-complaints/storage/";

    public FileStorageServiceTest(String name) {
        super(name);
    }

    protected void setUp() throws Exception {
        super.setUp();
        // Create test storage directory
        storageDir = new File(TEST_STORAGE_DIR);
        storageDir.mkdirs();
        
        // Initialize service with test directory
        storageService = new FileStorageService(TEST_STORAGE_DIR);
        
        // Create test complaint
        Resident resident = new Resident("Test User", "1234567890");
        Apartment apartment = new Apartment('A', 1);
        testComplaint = new Complaint(
            "Test complaint", 
            Complaint.Subject.PLUMBING, 
            resident, 
            apartment
        );
    }

    protected void tearDown() throws Exception {
        super.tearDown();
        // Clean up test directory
        deleteDirectory(storageDir);
        storageService = null;
        testComplaint = null;
    }


    

    public void testUpdateNonexistentComplaint() {
        Complaint nonexistent = new Complaint(
            "Nonexistent",
            Complaint.Subject.PLUMBING,
            testComplaint.getResident(),
            testComplaint.getApartment()
        );
        
        boolean updated = storageService.updateComplaint(nonexistent);
        assertTrue("Update should fail for nonexistent complaint", 
            !updated);
    }

    public void testSaveInvalidComplaint() {
        try {
            storageService.saveComplaint(null);
            fail("Should throw exception for null complaint");
        } catch (RuntimeException e) {
            // Expected
            assertTrue(true);
        }
    }



    public void testCOBOLRecordFormat() {
        storageService.saveComplaint(testComplaint);
        List<Complaint> complaints = storageService.loadAllComplaints();
        Complaint loadedComplaint = (Complaint) complaints.get(0);
        
        // Convert to COBOL format
        String cobolRecord = loadedComplaint.toCOBOLFormat();
        assertEquals("COBOL record should be correct length",
            150, cobolRecord.length());
    }

    // Helper method to load partition file
    private Vector loadPartitionFile(File file) {
        Vector complaints = new Vector();
        try {
            java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.FileReader(file)
            );
            String line;
            while ((line = reader.readLine()) != null) {
                complaints.addElement(
                    Complaint.fromCOBOLFormat(line)
                );
            }
            reader.close();
        } catch (Exception e) {
            fail("Error reading partition file: " + e.getMessage());
        }
        return complaints;
    }

    // Helper method to recursively delete directory
    private void deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                deleteDirectory(new File(dir, children[i]));
            }
        }
        dir.delete();
    }

    // Test suite method
    public static junit.framework.Test suite() {
        return new junit.framework.TestSuite(FileStorageServiceTest.class);
    }

    // Main method to run tests
    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }
}

