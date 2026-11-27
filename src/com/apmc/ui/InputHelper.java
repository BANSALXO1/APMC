package com.apmc.ui;

import java.util.NoSuchElementException;
import java.util.Scanner;

// All console input goes through here so wrong typing never crashes the program.
public class InputHelper {

    private final Scanner scanner = new Scanner(System.in);

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String line = nextLine(prompt);
            try {
                int value = Integer.parseInt(line.trim());
                if (value < min || value > max) {
                    System.out.println("Enter a number between " + min + " and " + max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("That is not a whole number, try again");
            }
        }
    }

    public double readPositiveDouble(String prompt) {
        while (true) {
            String line = nextLine(prompt);
            try {
                double value = Double.parseDouble(line.trim());
                if (value <= 0) {
                    System.out.println("Value should be more than 0");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("That is not a valid number, try again");
            }
        }
    }

    public String readText(String prompt) {
        while (true) {
            String line = nextLine(prompt).trim();
            if (line.isEmpty()) {
                System.out.println("This cannot be empty");
                continue;
            }
            if (line.contains(",")) {
                System.out.println("No commas please, they break the CSV file");
                continue;
            }
            return line;
        }
    }

    // quick phone check: exactly 10 digits
    public String readPhone(String prompt) {
        while (true) {
            String phone = readText(prompt);
            if (phone.length() == 10 && phone.matches("\\d+")) {
                return phone;
            }
            System.out.println("Phone number should be 10 digits");
        }
    }

    // reads text and parses it ourselves, so a bad token never stays in the buffer
    private String nextLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("End of input");
        }
        return scanner.nextLine();
    }
}
