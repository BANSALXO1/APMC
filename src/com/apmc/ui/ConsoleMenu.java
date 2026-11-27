package com.apmc.ui;

import com.apmc.exception.InvalidBidException;
import com.apmc.exception.ResourceNotFoundException;
import com.apmc.model.Bid;
import com.apmc.model.Bill;
import com.apmc.model.Farmer;
import com.apmc.model.ProduceLot;
import com.apmc.model.Trader;
import com.apmc.model.User;
import com.apmc.service.AuctionService;
import com.apmc.service.BillingService;
import com.apmc.service.UserService;

import java.util.List;

// Menu loop and console output. All the actual work is done by the services.
public class ConsoleMenu {

    private final UserService userService;
    private final AuctionService auctionService;
    private final BillingService billingService;
    private final InputHelper input = new InputHelper();

    public ConsoleMenu(UserService userService, AuctionService auctionService,
                       BillingService billingService) {
        this.userService = userService;
        this.auctionService = auctionService;
        this.billingService = billingService;
    }

    public void start() {
        System.out.println("========================================================");
        System.out.println("   APMC MANDI AUCTION & BILLING SYSTEM");
        System.out.println("========================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readInt("Choice (1-9): ", 1, 9);
            try {
                running = handleChoice(choice);
            } catch (InvalidBidException | ResourceNotFoundException | IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
            System.out.println("--------------------------------------------------------");
        }
    }

    private void printMenu() {
        System.out.println("1. Register Farmer");
        System.out.println("2. Register Trader");
        System.out.println("3. View Registered Users");
        System.out.println("4. Add Produce Lot");
        System.out.println("5. List Active Lots");
        System.out.println("6. Place Bid");
        System.out.println("7. Close Auction & Generate Bill");
        System.out.println("8. View Bills");
        System.out.println("9. Exit");
    }

    private boolean handleChoice(int choice)
            throws InvalidBidException, ResourceNotFoundException {

        switch (choice) {
            case 1:
                registerFarmer();
                return true;
            case 2:
                registerTrader();
                return true;
            case 3:
                showUsers();
                return true;
            case 4:
                addLot();
                return true;
            case 5:
                showActiveLots();
                return true;
            case 6:
                placeBid();
                return true;
            case 7:
                closeAuctionAndBill();
                return true;
            case 8:
                showBills();
                return true;
            default:
                System.out.println("Bye, thanks for using the system.");
                return false;
        }
    }

    private void registerFarmer() {
        String name = input.readText("Farmer name: ");
        String phone = input.readPhone("Phone: ");
        String village = input.readText("Village: ");
        Farmer farmer = userService.registerFarmer(name, phone, village);
        System.out.println("Farmer added: " + farmer);
    }

    private void registerTrader() {
        String name = input.readText("Trader name: ");
        String phone = input.readPhone("Phone: ");
        String shopName = input.readText("Shop name: ");
        Trader trader = userService.registerTrader(name, phone, shopName);
        System.out.println("Trader added: " + trader);
    }

    private void showUsers() {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users registered so far.");
            return;
        }
        System.out.println("ID     | Role   | Name                 | Phone      | Extra");
        System.out.println("--------------------------------------------------------");
        for (User user : users) {
            System.out.println(user); // getRole() picks Farmer or Trader at runtime
        }
    }

    private void addLot() throws ResourceNotFoundException {
        String farmerId = input.readText("Farmer ID (like F1): ");
        String cropName = input.readText("Crop name: ");
        double quantity = input.readPositiveDouble("Quantity in quintals: ");
        double basePrice = input.readPositiveDouble("Base price per quintal (INR): ");
        ProduceLot lot = auctionService.addLot(farmerId, cropName, quantity, basePrice);
        System.out.println("Lot added: " + lot);
    }

    private void showActiveLots() {
        List<ProduceLot> lots = auctionService.listActiveLots();
        if (lots.isEmpty()) {
            System.out.println("No open lots right now.");
            return;
        }
        System.out.println("Open lots:");
        for (ProduceLot lot : lots) {
            System.out.println("  " + lot);
        }
    }

    private void placeBid() throws ResourceNotFoundException, InvalidBidException {
        String lotId = input.readText("Lot ID (like L1): ");
        String traderId = input.readText("Trader ID (like T1): ");
        double amount = input.readPositiveDouble("Bid per quintal (INR): ");
        Bid bid = auctionService.placeBid(lotId, traderId, amount);
        System.out.println("Bid accepted: " + bid);
    }

    private void closeAuctionAndBill() throws ResourceNotFoundException, InvalidBidException {
        String lotId = input.readText("Lot ID to close: ");
        ProduceLot lot = auctionService.closeAuction(lotId);
        Bill bill = billingService.generateBill(lot);
        Trader winner = userService.findTrader(bill.getTraderId());
        System.out.println("Auction closed for " + lot.getLotId()
                + ". Winner: " + winner.getName() + " (" + winner.getId() + ")");
        System.out.println(bill.toDisplayString());
    }

    private void showBills() {
        List<Bill> bills = billingService.getBills();
        if (bills.isEmpty()) {
            System.out.println("No bills yet.");
            return;
        }
        for (Bill bill : bills) {
            System.out.println(bill.toDisplayString());
            System.out.println();
        }
    }
}
