package com.apmc.model;

// A farmer who brings produce to the mandi.
public class Farmer extends User {

    private final String village;

    public Farmer(String id, String name, String phone, String village) {
        super(id, name, phone);
        this.village = village;
    }

    public String getVillage() {
        return village;
    }

    @Override
    public String getRole() {
        return "Farmer";
    }

    @Override
    public String toString() {
        return super.toString() + " | Village: " + village;
    }
}
