package com.apmc.model;

// A trader (shop owner) who bids on lots.
public class Trader extends User {

    private final String shopName;

    public Trader(String id, String name, String phone, String shopName) {
        super(id, name, phone);
        this.shopName = shopName;
    }

    public String getShopName() {
        return shopName;
    }

    @Override
    public String getRole() {
        return "Trader";
    }

    @Override
    public String toString() {
        return super.toString() + " | Shop: " + shopName;
    }
}
