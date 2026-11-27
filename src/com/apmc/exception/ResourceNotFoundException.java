package com.apmc.exception;

// Thrown when a farmer, trader or lot ID does not exist.
public class ResourceNotFoundException extends Exception {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
