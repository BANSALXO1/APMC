package com.apmc.model;

// Common fields for every person in the mandi. Farmer and Trader extend this.
public abstract class User {

    private final String id;
    private final String name;
    private final String phone;

    protected User(String id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    // each subclass returns its own label, e.g. "Farmer"
    public abstract String getRole();

    @Override
    public String toString() {
        return id + " | " + getRole() + " | " + name + " | " + phone;
    }
}
