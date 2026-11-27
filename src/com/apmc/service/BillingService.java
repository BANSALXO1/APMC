package com.apmc.service;

import com.apmc.model.Bid;
import com.apmc.model.Bill;
import com.apmc.model.ProduceLot;
import com.apmc.util.IdGenerator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Works out the mandi bill:
//   Produce Total = quintals x winning rate
//   Mandi Fee     = 2%   of Produce Total
//   Commission    = 1.5% of Produce Total
//   Net Payable   = Produce Total + Mandi Fee + Commission
public class BillingService {

    public static final double MANDI_FEE_RATE = 0.02;
    public static final double COMMISSION_RATE = 0.015;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final List<Bill> bills = new ArrayList<>();
    private final IdGenerator idGenerator;

    public BillingService(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    public Bill generateBill(ProduceLot lot) {

        Bid winningBid = lot.getHighestBid();
        if (winningBid == null) {
            throw new IllegalStateException("Lot " + lot.getLotId() + " has no winning bid");
        }

        // fee and commission are charged on the produce total, not on the rate
        double produceTotal = round(lot.getQuantityQuintals() * winningBid.getAmountPerQuintal());
        double mandiFee = round(produceTotal * MANDI_FEE_RATE);
        double commission = round(produceTotal * COMMISSION_RATE);
        double netPayable = round(produceTotal + mandiFee + commission);

        Bill bill = new Bill(idGenerator.nextBillId(), lot.getLotId(), lot.getFarmerId(),
                winningBid.getTraderId(), lot.getCropName(), lot.getQuantityQuintals(),
                winningBid.getAmountPerQuintal(), produceTotal, mandiFee, commission,
                netPayable, LocalDateTime.now().format(DATE_FORMAT));

        bills.add(bill);
        return bill;
    }

    public List<Bill> getBills() {
        return bills;
    }

    public void restoreBill(Bill bill) {
        bills.add(bill);
    }

    // keep money to 2 decimal places
    private double round(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
