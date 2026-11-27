package com.apmc.exception;

// Thrown when a bid breaks the rules: too low, lot closed, or closing a lot with no bids.
public class InvalidBidException extends Exception {

    public InvalidBidException(String message) {
        super(message);
    }
}
