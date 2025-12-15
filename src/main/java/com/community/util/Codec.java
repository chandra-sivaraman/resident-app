package com.community.util;

import com.community.model.Apartment;
import com.community.model.Complaint;
import com.community.model.Resident;
import com.ibm.icu.text.UnicodeCompressor;
import com.ibm.icu.text.UnicodeDecompressor;
import org.apache.log4j.Logger;

import java.io.*;
import java.util.Vector;

public class Codec {
    private static final Logger logger = Logger.getLogger(Codec.class);
    private static final String BINARY_FILE = "complaints/storage/complaints.bin";
    private static final String LINE_SEPARATOR = System.getProperty("line.separator");
    private static final byte[] SEPARATOR_BYTES = LINE_SEPARATOR.getBytes();

    public static void write(Complaint[] complaints) {
        File file = new File(BINARY_FILE);
        file.getParentFile().mkdirs();

        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        DataOutputStream dos = null;

        try {
            fos = new FileOutputStream(file, true);
            bos = new BufferedOutputStream(fos);
            dos = new DataOutputStream(bos);

            for (int i = 0; i < complaints.length; i++) {
                // Get COBOL format string
                String cobolRecord = complaints[i].toCOBOLFormat();
                System.out.println("COBOL Record length:" + cobolRecord.length());
                // Convert to bytes
                byte[] recordBytes = cobolRecord.getBytes();
                System.out.println("Byte array : " + recordBytes.length + " bytes["+recordBytes+"]");

                // Compress using ICU4J
                //byte[] compressedBytes = new byte[recordBytes.length * 2]; // Allow for expansion
                byte[] compressedBytes = UnicodeCompressor.compress(
                    cobolRecord
                );
                System.out.println(compressedBytes.length + " bytes");

                // Write compressed length first
                dos.writeInt(compressedBytes.length);
                
                // Write compressed data
                dos.write(compressedBytes);
                System.out.println(compressedBytes);
                // Write separator
                dos.write(SEPARATOR_BYTES);

                logger.debug("Written complaint: " + complaints[i].getComplaintId() + 
                           " (Original: " + cobolRecord.toCharArray().length + 
                           " bytes, Compressed: " + compressedBytes.length + " bytes)");
            }

            logger.info("Successfully wrote " + complaints.length + " complaints");

        } catch (IOException e) {
            logger.error("Error writing complaints: " + e.getMessage());
            throw new RuntimeException("Failed to write complaints", e);
        } finally {
            try {
                if (dos != null) dos.close();
                if (bos != null) bos.close();
                if (fos != null) fos.close();
            } catch (IOException e) {
                logger.error("Error closing streams: " + e.getMessage());
            }
        }
    }

    public Complaint[] read() {
        Vector complaints = new Vector();
        File file = new File(BINARY_FILE);

        if (!file.exists()) {
            logger.warn("Binary file not found: " + BINARY_FILE);
            return new Complaint[0];
        }

        FileInputStream fis = null;
        BufferedInputStream bis = null;
        DataInputStream dis = null;

        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);

            while (dis.available() > 0) {
                try {
                    // Read compressed length
                    int compressedLength = dis.readInt();
                    
                    // Read compressed data
                    byte[] compressedBytes = new byte[compressedLength];
                    dis.readFully(compressedBytes);
                    
                    // Skip separator
                    dis.skip(SEPARATOR_BYTES.length);

                    // Decompress using ICU4J
                    //byte[] decompressedBytes = new byte[compressedLength * 4]; // Allow for expansion
                    String cobolRecord = UnicodeDecompressor.decompress(
                        compressedBytes
                    );

                    

                    // Create complaint object
                    complaints.addElement(Complaint.fromCOBOLFormat(cobolRecord));

                } catch (EOFException e) {
                    break; // End of file reached
                }
            }

            logger.info("Successfully read " + complaints.size() + " complaints");

        } catch (IOException e) {
            logger.error("Error reading complaints: " + e.getMessage());
            throw new RuntimeException("Failed to read complaints", e);
        } finally {
            try {
                if (dis != null) dis.close();
                if (bis != null) bis.close();
                if (fis != null) fis.close();
            } catch (IOException e) {
                logger.error("Error closing streams: " + e.getMessage());
            }
        }

        Complaint[] result = new Complaint[complaints.size()];
        complaints.copyInto(result);
        return result;
    }

    public static void write(Complaint complaint) {
        Complaint[] array = new Complaint[1];
        array[0] = complaint;
        write(array);
    }

    public void verifyFile() {
        File file = new File(BINARY_FILE);
        if (!file.exists()) {
            logger.warn("Binary file not found: " + BINARY_FILE);
            return;
        }

        FileInputStream fis = null;
        BufferedInputStream bis = null;
        DataInputStream dis = null;

        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);

            int recordCount = 0;
            long totalOriginalSize = 0;
            long totalCompressedSize = 0;

            while (dis.available() > 0) {
                try {
                    // Read compressed length
                    int compressedLength = dis.readInt();
                    
                    // Read compressed data
                    byte[] compressedBytes = new byte[compressedLength];
                    dis.readFully(compressedBytes);
                    
                    // Skip separator
                    dis.skip(SEPARATOR_BYTES.length);

                    // Decompress
                    byte[] decompressedBytes = new byte[compressedLength * 4];
                    String record = UnicodeDecompressor.decompress(
                        compressedBytes
                    );

                    recordCount++;
                    totalOriginalSize += record.length();
                    totalCompressedSize += compressedLength;

                    // Print record details
                    //String record = new String(decompressedBytes, 0, decompressedLength);
                    logger.debug("Record " + recordCount + ":\n" + record);

                } catch (EOFException e) {
                    break;
                }
            }

            double compressionRatio = (double)totalCompressedSize / totalOriginalSize;
            logger.info(String.format(
                "File contains %d records\nOriginal size: %d bytes\n" +
                "Compressed size: %d bytes\nCompression ratio: %.2f",
                recordCount, totalOriginalSize, totalCompressedSize, compressionRatio
            ));

        } catch (IOException e) {
            logger.error("Error verifying file: " + e.getMessage());
        } finally {
            try {
                if (dis != null) dis.close();
                if (bis != null) bis.close();
                if (fis != null) fis.close();
            } catch (IOException e) {
                logger.error("Error closing streams: " + e.getMessage());
            }
        }
    }

    // Test method
    /**
    public static void main(String[] args) {
        try {
            Codec codec = new Codec();
            
            // Create test complaints
            Vector testComplaints = new Vector();
            
            // Add several test complaints with different data
            testComplaints.addElement(createTestComplaint(
                'A', 1, 
                "عندما غادرت المنزل كان عمري",
                Complaint.Subject.PLUMBING
            ));
            
            testComplaints.addElement(createTestComplaint(
                'B', 15, 
                "当我离开家时，我的年龄是 21",
                Complaint.Subject.LIFT
            ));
            
            testComplaints.addElement(createTestComplaint(
                'C', 24, 
                "向系统添加了新映像。",
                Complaint.Subject.ELECTRICAL
            ));

            // Convert Vector to array
            Complaint[] complaints = new Complaint[testComplaints.size()];
            testComplaints.copyInto(complaints);
            
            // Write complaints
            System.out.println("Writing " + complaints.length + " complaints...");
            codec.write(complaints);
            
            // Read complaints back
            System.out.println("\nReading complaints...");
            Complaint[] readComplaints = codec.read();
            System.out.println("Read " + readComplaints.length + " complaints");
            
            // Print details of each complaint
            for (int i = 0; i < readComplaints.length; i++) {
                Complaint c = readComplaints[i];
                System.out.println("\nComplaint " + (i + 1) + ":");
                System.out.println("ID: " + c.getComplaintId());
                System.out.println("Apartment: " + c.getApartment().getApartmentId());
                System.out.println("Subject: " + c.getSubject());
                System.out.println("Summary: " + c.getSummary());
                System.out.println("Status: " + c.getStatus());
            }
            
            // Verify file and show compression statistics
            System.out.println("\nVerifying file contents and compression...");
            codec.verifyFile();
            
        } catch (Exception e) {
            System.err.println("Error in test: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Helper method to create test complaints
    private static Complaint createTestComplaint(
        char block, 
        int doorNumber, 
        String summary, 
        Complaint.Subject subject
    ) {
        Resident resident = new Resident(
            "Resident " + block + doorNumber, 
            "1234567890"
        );
        Apartment apartment = new Apartment(block, doorNumber);
        return new Complaint(summary, subject, resident, apartment);
    }
        */

}
