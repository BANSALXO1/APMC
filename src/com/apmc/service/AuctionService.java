package com.apmc.service;

import com.apmc.exception.InvalidBidException;
import com.apmc.exception.ResourceNotFoundException;
import com.apmc.model.Bid;
import com.apmc.model.Bill;
import com.apmc.model.ProduceLot;
import com.apmc.util.IdGenerator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Lots and bids live here. Billing is done by BillingService.
public class AuctionService {

    private final Map<String, ProduceLot> lots = new HashMap<>();
    private final Map<String, Bid> bids = new HashMap<>();
    private final UserService userService;
    private final IdGenerator idGenerator;

    public AuctionService(UserService userService, IdGenerator idGenerator) {
        this.userService = userService;
        this.idGenerator = idGenerator;
    }

    public ProduceLot addLot(String farmerId, String cropName,
                             double quantityQuintals, double basePricePerQuintal)
            throws ResourceNotFoundException {

        userService.findFarmer(farmerId); // throws if the farmer does not exist

        if (quantityQuintals <= 0) {
            throw new IllegalArgumentException("Quantity must be more than 0");
        }
        if (basePricePerQuintal <= 0) {
            throw new IllegalArgumentException("Base price must be more than 0");
        }

        ProduceLot lot = new ProduceLot(idGenerator.nextLotId(), farmerId, cropName,
                quantityQuintals, basePricePerQuintal);
        lots.put(lot.getLotId(), lot);
        return lot;
    }

    // a bid is accepted only if the lot is open, the trader exists and the
    // amount is above the base price and the current highest bid
    public Bid placeBid(String lotId, String traderId, double amountPerQuintal)
            throws ResourceNotFoundException, InvalidBidException {

        ProduceLot lot = findLot(lotId);

        if (!lot.isOpen()) {
            throw new InvalidBidException("Lot " + lotId + " is already closed");
        }

        userService.findTrader(traderId); // throws if the trader does not exist

        if (amountPerQuintal <= 0) {
            throw new InvalidBidException("Bid should be more than 0");
        }
        if (amountPerQuintal <= lot.getBasePricePerQuintal()) {
            throw new InvalidBidException("Bid should be above the base price ("
                    + Bill.formatInr(lot.getBasePricePerQuintal()) + ")");
        }
        Bid highest = lot.getHighestBid();
        if (highest != null && amountPerQuintal <= highest.getAmountPerQuintal()) {
            throw new InvalidBidException("Bid should be higher than current highest bid ("
                    + Bill.formatInr(highest.getAmountPerQuintal()) + ")");
        }

        Bid bid = new Bid(idGenerator.nextBidId(), lotId, traderId, amountPerQuintal);
        bids.put(bid.getBidId(), bid);
        lot.setHighestBid(bid);
        return bid;
    }

    // closes the lot and returns it, so the caller can make the bill
    public ProduceLot closeAuction(String lotId)
            throws ResourceNotFoundException, InvalidBidException {

        ProduceLot lot = findLot(lotId);

        if (!lot.isOpen()) {
            throw new InvalidBidException("Lot " + lotId + " is already closed");
        }
        if (lot.getHighestBid() == null) {
            throw new InvalidBidException("Lot " + lotId + " has no bids, cannot close it");
        }

        lot.markAsSold();
        return lot;
    }

    public List<ProduceLot> listActiveLots() {
        List<ProduceLot> active = new ArrayList<>();
        for (ProduceLot lot : lots.values()) {
            if (lot.isOpen()) {
                active.add(lot);
            }
        }
        return active;
    }

    public ProduceLot findLot(String lotId) throws ResourceNotFoundException {
        ProduceLot lot = lots.get(lotId);
        if (lot == null) {
            throw new ResourceNotFoundException("Lot not found: " + lotId);
        }
        return lot;
    }

    // returns null when there is no such bid, used while relinking a saved lot
    public Bid findBidOrNull(String bidId) {
        return bids.get(bidId);
    }

    public Collection<ProduceLot> getLots() {
        return lots.values();
    }

    public Collection<Bid> getBids() {
        return bids.values();
    }

    // used by FileStorageService when loading saved records
    public void restoreLot(ProduceLot lot) {
        lots.put(lot.getLotId(), lot);
    }

    public void restoreBid(Bid bid) {
        bids.put(bid.getBidId(), bid);
    }
}
