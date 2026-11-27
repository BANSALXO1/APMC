package com.apmc.model;

import java.text.DecimalFormat;

// The bill printed when an auction closes. Money is kept as double and only
// formatted while printing, so the screen always shows "INR 2,500.00".
public class Bill {

    // pattern fixes 3-digit grouping, so it looks the same on every locale
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    private final String billId;
    private final String lotId;
    private final String farmerId;
    private final String traderId;
    private final String cropName;
    private final double quantityQuintals;
    private final double ratePerQuintal;
    private final double produceTotal;
    private final double mandiFee;
    private final double commission;
    private final double netPayable;
    private final String billDate;

    public Bill(String billId, String lotId, String farmerId, String traderId,
                String cropName, double quantityQuintals, double ratePerQuintal,
                double produceTotal, double mandiFee, double commission,
                double netPayable, String billDate) {
        this.billId = billId;
        this.lotId = lotId;
        this.farmerId = farmerId;
        this.traderId = traderId;
        this.cropName = cropName;
        this.quantityQuintals = quantityQuintals;
        this.ratePerQuintal = ratePerQuintal;
        this.produceTotal = produceTotal;
        this.mandiFee = mandiFee;
        this.commission = commission;
        this.netPayable = netPayable;
        this.billDate = billDate;
    }

    public static String formatInr(double amount) {
        return "INR " + MONEY.format(amount);
    }

    public String getBillId() {
        return billId;
    }

    public String getLotId() {
        return lotId;
    }

    public String getFarmerId() {
        return farmerId;
    }

    public String getTraderId() {
        return traderId;
    }

    public String getCropName() {
        return cropName;
    }

    public double getQuantityQuintals() {
        return quantityQuintals;
    }

    public double getRatePerQuintal() {
        return ratePerQuintal;
    }

    public double getProduceTotal() {
        return produceTotal;
    }

    public double getMandiFee() {
        return mandiFee;
    }

    public double getCommission() {
        return commission;
    }

    public double getNetPayable() {
        return netPayable;
    }

    public String getBillDate() {
        return billDate;
    }

    public String toDisplayString() {
        StringBuilder text = new StringBuilder();
        text.append("--------------------------------------------------------\n");
        text.append("BILL ").append(billId).append("   Date: ").append(billDate).append('\n');
        text.append("Lot: ").append(lotId).append("   Crop: ").append(cropName).append('\n');
        text.append("Farmer: ").append(farmerId).append("   Trader: ").append(traderId).append('\n');
        text.append("--------------------------------------------------------\n");
        text.append(String.format("%-27s %20s%n", "Quantity",
                String.format("%.2f", quantityQuintals) + " quintals"));
        text.append(String.format("%-27s %20s%n", "Rate per quintal",
                formatInr(ratePerQuintal)));
        text.append(String.format("%-27s %20s%n", "Produce Total",
                formatInr(produceTotal)));
        text.append(String.format("%-27s %20s%n", "Mandi Fee (2%)",
                formatInr(mandiFee)));
        text.append(String.format("%-27s %20s%n", "Commission (1.5%)",
                formatInr(commission)));
        text.append("--------------------------------------------------------\n");
        text.append(String.format("%-27s %20s%n", "NET PAYABLE",
                formatInr(netPayable)));
        text.append("--------------------------------------------------------");
        return text.toString();
    }
}
