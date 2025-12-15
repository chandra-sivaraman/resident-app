package com.community.model;

import java.util.ArrayList;
import java.util.List;

import com.google.common.base.Objects;

public class Resident {
    private String name;
    private String phoneNumber;
    private List<Apartment> apartments;
    
    public Resident(String name, String phoneNumber) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.apartments = new ArrayList<>();
    }

    public void addApartment(Apartment apartment) {
        apartments.add(apartment);
    }

    // Getters and setters
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
    public List<Apartment> getApartments() { return new ArrayList<>(apartments); }

    public String toString(){
        return Objects.toStringHelper(this)
       .add("Name", this.name)
       .add("Phone Number", this.phoneNumber)
       .toString();
    }
}

