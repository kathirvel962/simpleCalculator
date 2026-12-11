package com.calculator.exception;

/**
 * Thrown when a requested persisted calculation cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
