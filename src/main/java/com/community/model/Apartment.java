package com.community.model;
import com.google.common.base.Objects;
public class Apartment {
    private char block;
    private int doorNumber;

    public Apartment(char block, int doorNumber) {
        if (block < 'A' || block > 'X') {
            throw new IllegalArgumentException("Block must be between A and X");
        }
        if (doorNumber < 1 || doorNumber > 24) {
            throw new IllegalArgumentException("Door number must be between 1 and 24");
        }
        this.block = block;
        this.doorNumber = doorNumber;
    }

    public String getApartmentId() {
        // Using StringBuilder instead of String concatenation
        return new StringBuilder()
            .append(block)
            .append(String.format("%02d", doorNumber))
            .toString();
    }

    // Getters
    public char getBlock() { 
        return block; 
    }
    
    public int getDoorNumber() { 
        return doorNumber; 
    }

    /*
    @Override
    public String toString() {
        return "Block " + block + ", Door " + doorNumber;
    }
    */

    public String toString(){
        return Objects.toStringHelper(this)
       .add("Block", this.block)
       .add("Door Number", this.doorNumber)
       .toString();
    }
}
