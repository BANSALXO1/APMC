package com.apmc.service;

import com.apmc.exception.ResourceNotFoundException;
import com.apmc.model.Farmer;
import com.apmc.model.Trader;
import com.apmc.model.User;
import com.apmc.util.IdGenerator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Holds all registered farmers and traders. HashMap makes an ID lookup a single get().
public class UserService {

    private final Map<String, Farmer> farmers = new HashMap<>();
    private final Map<String, Trader> traders = new HashMap<>();
    private final IdGenerator idGenerator;

    public UserService(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    public Farmer registerFarmer(String name, String phone, String village) {
        Farmer farmer = new Farmer(idGenerator.nextFarmerId(), name, phone, village);
        farmers.put(farmer.getId(), farmer);
        return farmer;
    }

    public Trader registerTrader(String name, String phone, String shopName) {
        Trader trader = new Trader(idGenerator.nextTraderId(), name, phone, shopName);
        traders.put(trader.getId(), trader);
        return trader;
    }

    public Farmer findFarmer(String farmerId) throws ResourceNotFoundException {
        Farmer farmer = farmers.get(farmerId);
        if (farmer == null) {
            throw new ResourceNotFoundException("Farmer not found: " + farmerId);
        }
        return farmer;
    }

    public Trader findTrader(String traderId) throws ResourceNotFoundException {
        Trader trader = traders.get(traderId);
        if (trader == null) {
            throw new ResourceNotFoundException("Trader not found: " + traderId);
        }
        return trader;
    }

    // farmers and traders in one list, so printing it calls getRole() on both types
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        users.addAll(farmers.values());
        users.addAll(traders.values());
        return users;
    }

    public Collection<Farmer> getFarmers() {
        return farmers.values();
    }

    public Collection<Trader> getTraders() {
        return traders.values();
    }

    // used by FileStorageService when loading saved records
    public void restoreFarmer(Farmer farmer) {
        farmers.put(farmer.getId(), farmer);
    }

    public void restoreTrader(Trader trader) {
        traders.put(trader.getId(), trader);
    }
}
