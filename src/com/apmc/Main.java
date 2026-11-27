package com.apmc;

import com.apmc.service.AuctionService;
import com.apmc.service.BillingService;
import com.apmc.service.FileStorageService;
import com.apmc.service.UserService;
import com.apmc.ui.ConsoleMenu;
import com.apmc.util.IdGenerator;

import java.io.IOException;
import java.util.NoSuchElementException;

public class Main {

    public static void main(String[] args) {
        IdGenerator idGenerator = new IdGenerator();
        UserService userService = new UserService(idGenerator);
        AuctionService auctionService = new AuctionService(userService, idGenerator);
        BillingService billingService = new BillingService(idGenerator);
        FileStorageService storage = new FileStorageService(
                userService, auctionService, billingService, idGenerator);

        try {
            storage.loadAll();
            System.out.println("Loaded saved data from data/");
        } catch (IOException e) {
            System.out.println("Could not load data: " + e.getMessage());
        }

        ConsoleMenu menu = new ConsoleMenu(userService, auctionService, billingService);
        try {
            menu.start();
        } catch (NoSuchElementException e) {
            System.out.println("\nNo input left, exiting...");
        } finally {
            // save even if the user ends input early with Ctrl+Z
            try {
                storage.saveAll();
                System.out.println("Data saved to data/. Bye!");
            } catch (IOException e) {
                System.out.println("Could not save data: " + e.getMessage());
            }
        }
    }
}
