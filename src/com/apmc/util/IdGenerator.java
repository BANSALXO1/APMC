package com.apmc.util;

// Short IDs like F1, T1, L1, B1 and BILL1.
public class IdGenerator {

    private int farmerCount = 0;
    private int traderCount = 0;
    private int lotCount = 0;
    private int bidCount = 0;
    private int billCount = 0;

    public String nextFarmerId() {
        farmerCount++;
        return "F" + farmerCount;
    }

    public String nextTraderId() {
        traderCount++;
        return "T" + traderCount;
    }

    public String nextLotId() {
        lotCount++;
        return "L" + lotCount;
    }

    public String nextBidId() {
        bidCount++;
        return "B" + bidCount;
    }

    public String nextBillId() {
        billCount++;
        return "BILL" + billCount;
    }

    // called for every loaded record, so counters continue after a restart
    public void syncId(String id) {
        if (id == null || id.isEmpty()) {
            return;
        }
        int number = numberPart(id);
        // BILL is checked first, otherwise "BILL1" would match the "B" prefix
        if (id.startsWith("BILL")) {
            billCount = Math.max(billCount, number);
        } else if (id.startsWith("F")) {
            farmerCount = Math.max(farmerCount, number);
        } else if (id.startsWith("T")) {
            traderCount = Math.max(traderCount, number);
        } else if (id.startsWith("L")) {
            lotCount = Math.max(lotCount, number);
        } else if (id.startsWith("B")) {
            bidCount = Math.max(bidCount, number);
        }
    }

    // 12 for "BILL12", 0 if the ID has no digits
    private int numberPart(String id) {
        int start = 0;
        while (start < id.length() && !Character.isDigit(id.charAt(start))) {
            start++;
        }
        if (start == id.length()) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(start));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
