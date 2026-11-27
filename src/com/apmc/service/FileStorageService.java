package com.apmc.service;

import com.apmc.model.Bid;
import com.apmc.model.Bill;
import com.apmc.model.Farmer;
import com.apmc.model.ProduceLot;
import com.apmc.model.Trader;
import com.apmc.util.IdGenerator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

// Saves and loads everything as plain CSV files in the data/ folder.
//   farmers.csv : id,name,phone,village
//   traders.csv : id,name,phone,shopName
//   bids.csv    : bidId,lotId,traderId,amountPerQuintal,bidTime
//   lots.csv    : lotId,farmerId,cropName,quantity,basePrice,status,highestBidId
//   bills.csv   : billId,lotId,farmerId,traderId,crop,quantity,rate,total,fee,commission,net,date
// One bad line is skipped with a warning so the rest of the data still loads.
public class FileStorageService {

    private static final Path DATA_DIR = Paths.get("data");
    private static final Path FARMERS_FILE = DATA_DIR.resolve("farmers.csv");
    private static final Path TRADERS_FILE = DATA_DIR.resolve("traders.csv");
    private static final Path LOTS_FILE = DATA_DIR.resolve("lots.csv");
    private static final Path BIDS_FILE = DATA_DIR.resolve("bids.csv");
    private static final Path BILLS_FILE = DATA_DIR.resolve("bills.csv");

    private final UserService userService;
    private final AuctionService auctionService;
    private final BillingService billingService;
    private final IdGenerator idGenerator;

    public FileStorageService(UserService userService, AuctionService auctionService,
                              BillingService billingService, IdGenerator idGenerator) {
        this.userService = userService;
        this.auctionService = auctionService;
        this.billingService = billingService;
        this.idGenerator = idGenerator;
    }

    public void loadAll() throws IOException {
        loadFarmers();
        loadTraders();
        loadBids(); // bids first, because lots point to their highest bid
        loadLots();
        loadBills();
    }

    public void saveAll() throws IOException {
        Files.createDirectories(DATA_DIR);

        List<String> farmerLines = new ArrayList<>();
        for (Farmer farmer : userService.getFarmers()) {
            farmerLines.add(String.join(",", farmer.getId(), farmer.getName(),
                    farmer.getPhone(), farmer.getVillage()));
        }
        Files.write(FARMERS_FILE, farmerLines, StandardCharsets.UTF_8);

        List<String> traderLines = new ArrayList<>();
        for (Trader trader : userService.getTraders()) {
            traderLines.add(String.join(",", trader.getId(), trader.getName(),
                    trader.getPhone(), trader.getShopName()));
        }
        Files.write(TRADERS_FILE, traderLines, StandardCharsets.UTF_8);

        List<String> lotLines = new ArrayList<>();
        for (ProduceLot lot : auctionService.getLots()) {
            String highestBidId = (lot.getHighestBid() == null) ? "" : lot.getHighestBid().getBidId();
            lotLines.add(String.join(",", lot.getLotId(), lot.getFarmerId(), lot.getCropName(),
                    Double.toString(lot.getQuantityQuintals()),
                    Double.toString(lot.getBasePricePerQuintal()),
                    lot.getStatus(), highestBidId));
        }
        Files.write(LOTS_FILE, lotLines, StandardCharsets.UTF_8);

        List<String> bidLines = new ArrayList<>();
        for (Bid bid : auctionService.getBids()) {
            bidLines.add(String.join(",", bid.getBidId(), bid.getLotId(), bid.getTraderId(),
                    Double.toString(bid.getAmountPerQuintal()), bid.getBidTime()));
        }
        Files.write(BIDS_FILE, bidLines, StandardCharsets.UTF_8);

        List<String> billLines = new ArrayList<>();
        for (Bill bill : billingService.getBills()) {
            billLines.add(String.join(",", bill.getBillId(), bill.getLotId(), bill.getFarmerId(),
                    bill.getTraderId(), bill.getCropName(),
                    Double.toString(bill.getQuantityQuintals()),
                    Double.toString(bill.getRatePerQuintal()),
                    Double.toString(bill.getProduceTotal()),
                    Double.toString(bill.getMandiFee()),
                    Double.toString(bill.getCommission()),
                    Double.toString(bill.getNetPayable()),
                    bill.getBillDate()));
        }
        Files.write(BILLS_FILE, billLines, StandardCharsets.UTF_8);
    }

    private void loadFarmers() throws IOException {
        if (!Files.exists(FARMERS_FILE)) {
            return;
        }
        for (String line : Files.readAllLines(FARMERS_FILE, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 4) {
                warn(FARMERS_FILE, line);
                continue;
            }
            Farmer farmer = new Farmer(parts[0], parts[1], parts[2], parts[3]);
            userService.restoreFarmer(farmer);
            idGenerator.syncId(farmer.getId()); // so the next ID is not a duplicate
        }
    }

    private void loadTraders() throws IOException {
        if (!Files.exists(TRADERS_FILE)) {
            return;
        }
        for (String line : Files.readAllLines(TRADERS_FILE, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 4) {
                warn(TRADERS_FILE, line);
                continue;
            }
            Trader trader = new Trader(parts[0], parts[1], parts[2], parts[3]);
            userService.restoreTrader(trader);
            idGenerator.syncId(trader.getId());
        }
    }

    private void loadBids() throws IOException {
        if (!Files.exists(BIDS_FILE)) {
            return;
        }
        for (String line : Files.readAllLines(BIDS_FILE, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 5) {
                warn(BIDS_FILE, line);
                continue;
            }
            try {
                Bid bid = new Bid(parts[0], parts[1], parts[2],
                        Double.parseDouble(parts[3]), parts[4]);
                auctionService.restoreBid(bid);
                idGenerator.syncId(bid.getBidId());
            } catch (NumberFormatException e) {
                warn(BIDS_FILE, line);
            }
        }
    }

    private void loadLots() throws IOException {
        if (!Files.exists(LOTS_FILE)) {
            return;
        }
        for (String line : Files.readAllLines(LOTS_FILE, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 6) {
                warn(LOTS_FILE, line);
                continue;
            }
            try {
                ProduceLot lot = new ProduceLot(parts[0], parts[1], parts[2],
                        Double.parseDouble(parts[3]), Double.parseDouble(parts[4]), parts[5]);
                if (parts.length > 6 && !parts[6].isEmpty()) {
                    // connect the lot back to its saved highest bid
                    lot.setHighestBid(auctionService.findBidOrNull(parts[6]));
                }
                auctionService.restoreLot(lot);
                idGenerator.syncId(lot.getLotId());
            } catch (NumberFormatException e) {
                warn(LOTS_FILE, line);
            }
        }
    }

    private void loadBills() throws IOException {
        if (!Files.exists(BILLS_FILE)) {
            return;
        }
        for (String line : Files.readAllLines(BILLS_FILE, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 12) {
                warn(BILLS_FILE, line);
                continue;
            }
            try {
                Bill bill = new Bill(parts[0], parts[1], parts[2], parts[3], parts[4],
                        Double.parseDouble(parts[5]), Double.parseDouble(parts[6]),
                        Double.parseDouble(parts[7]), Double.parseDouble(parts[8]),
                        Double.parseDouble(parts[9]), Double.parseDouble(parts[10]),
                        parts[11]);
                billingService.restoreBill(bill);
                idGenerator.syncId(bill.getBillId());
            } catch (NumberFormatException e) {
                warn(BILLS_FILE, line);
            }
        }
    }

    private void warn(Path file, String line) {
        System.out.println("Skipping bad line in " + file.getFileName() + ": " + line);
    }
}
