package com.apmc.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// One bid on one lot. Amount is per quintal, same unit as the base price.
public class Bid {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final String bidId;
    private final String lotId;
    private final String traderId;
    private final double amountPerQuintal;
    private final String bidTime;

    public Bid(String bidId, String lotId, String traderId, double amountPerQuintal) {
        this(bidId, lotId, traderId, amountPerQuintal, LocalDateTime.now().format(FORMAT));
    }

    // loader passes the time that was saved in the file
    public Bid(String bidId, String lotId, String traderId, double amountPerQuintal, String bidTime) {
        this.bidId = bidId;
        this.lotId = lotId;
        this.traderId = traderId;
        this.amountPerQuintal = amountPerQuintal;
        this.bidTime = bidTime;
    }

    public String getBidId() {
        return bidId;
    }

    public String getLotId() {
        return lotId;
    }

    public String getTraderId() {
        return traderId;
    }

    public double getAmountPerQuintal() {
        return amountPerQuintal;
    }

    public String getBidTime() {
        return bidTime;
    }

    @Override
    public String toString() {
        return bidId + " | lot " + lotId + " | trader " + traderId
                + " | " + Bill.formatInr(amountPerQuintal) + "/quintal | " + bidTime;
    }
}
