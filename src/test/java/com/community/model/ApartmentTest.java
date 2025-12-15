package com.community.model;

import junit.framework.TestCase;

public class ApartmentTest extends TestCase {
    private Apartment apartment;

    public ApartmentTest(String name) {
        super(name);
    }

    protected void setUp() throws Exception {
        super.setUp();
        apartment = new Apartment('A', 1);
    }

    protected void tearDown() throws Exception {
        super.tearDown();
        apartment = null;
    }

    public void testValidApartmentCreation() {
        assertEquals('A', apartment.getBlock());
        assertEquals(1, apartment.getDoorNumber());
    }

    public void testInvalidBlock() {
        try {
            new Apartment('Y', 1);
            fail("Should throw IllegalArgumentException for invalid block");
        } catch (IllegalArgumentException e) {
            // Expected exception
            assertTrue(e.getMessage().contains("Block must be between A and X"));
        }
    }

    public void testInvalidDoorNumber() {
        try {
            new Apartment('A', 25);
            fail("Should throw IllegalArgumentException for invalid door number");
        } catch (IllegalArgumentException e) {
            // Expected exception
            assertTrue(e.getMessage().contains("Door number must be between 1 and 24"));
        }
    }

    public void testApartmentIdFormat() {
        assertEquals("A01", apartment.getApartmentId());
        
        // Test different combinations
        Apartment apt1 = new Apartment('B', 5);
        assertEquals("B05", apt1.getApartmentId());
        
        Apartment apt2 = new Apartment('X', 24);
        assertEquals("X24", apt2.getApartmentId());
    }

    public void testToString() {
        assertEquals("Apartment{Block=A, Door Number=1}", apartment.toString());
        
        // Test different combinations
        Apartment apt1 = new Apartment('B', 5);
        assertEquals("Apartment{Block=B, Door Number=5}", apt1.toString());
        
        Apartment apt2 = new Apartment('X', 24);
        assertEquals("Apartment{Block=X, Door Number=24}", apt2.toString());
    }

    public void testBoundaryValues() {
        // Test minimum valid values
        Apartment minApt = new Apartment('A', 1);
        assertEquals('A', minApt.getBlock());
        assertEquals(1, minApt.getDoorNumber());

        // Test maximum valid values
        Apartment maxApt = new Apartment('X', 24);
        assertEquals('X', maxApt.getBlock());
        assertEquals(24, maxApt.getDoorNumber());
    }

    public void testInvalidBoundaryValues() {
        // Test block character before 'A'
        try {
            new Apartment('@', 1);
            fail("Should throw IllegalArgumentException for block before 'A'");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        // Test block character after 'X'
        try {
            new Apartment('Y', 1);
            fail("Should throw IllegalArgumentException for block after 'X'");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        // Test door number less than 1
        try {
            new Apartment('A', 0);
            fail("Should throw IllegalArgumentException for door number < 1");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        // Test door number greater than 24
        try {
            new Apartment('A', 25);
            fail("Should throw IllegalArgumentException for door number > 24");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    // Test suite method
    public static junit.framework.Test suite() {
        return new junit.framework.TestSuite(ApartmentTest.class);
    }

    // Main method to run tests
    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }
}
