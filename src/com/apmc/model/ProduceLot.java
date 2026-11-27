package com.apmc.model;

// One lot of produce listed by a farmer. Status is just a String: OPEN or SOLD.
public class ProduceLot {

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_SOLD = "SOLD";

    private final String lotId;
    private final String farmerId;
    private final String cropName;
    private final double quantityQuintals;
    private final double basePricePerQuintal;
    private String status;
    private Bid highestBid; // becomes the winning bid once the lot is sold

    public ProduceLot(String lotId, String farmerId, String cropName,
                      double quantityQuintals, double basePricePerQuintal) {
        this(lotId, farmerId, cropName, quantityQuintals, basePricePerQuintal, STATUS_OPEN);
    }

    // loader uses this one because it also has the saved status
    public ProduceLot(String lotId, String farmerId, String cropName,
                      double quantityQuintals, double basePricePerQuintal, String status) {
        this.lotId = lotId;
        this.farmerId = farmerId;
        this.cropName = cropName;
        this.quantityQuintals = quantityQuintals;
        this.basePricePerQuintal = basePricePerQuintal;
        this.status = status;
    }

    public String getLotId() {
        return lotId;
    }

    public String getFarmerId() {
        return farmerId;
    }

    public String getCropName() {
        return cropName;
    }

    public double getQuantityQuintals() {
        return quantityQuintals;
    }

    public double getBasePricePerQuintal() {
        return basePricePerQuintal;
    }

    public String getStatus() {
        return status;
    }

    public Bid getHighestBid() {
        return highestBid;
    }

    public void setHighestBid(Bid highestBid) {
        this.highestBid = highestBid;
    }

    public boolean isOpen() {
        return STATUS_OPEN.equals(status);
    }

    public void markAsSold() {
        this.status = STATUS_SOLD;
    }

    @Override
    public String toString() {
        String bidInfo = (highestBid == null)
                ? "no bids"
                : "highest " + Bill.formatInr(highestBid.getAmountPerQuintal())
                  + "/quintal by " + highestBid.getTraderId();
        return lotId + " | " + cropName
                + " | " + String.format("%.1f", quantityQuintals) + " quintals"
                + " | base " + Bill.formatInr(basePricePerQuintal) + "/quintal"
                + " | " + status + " | " + bidInfo;
    }
}
