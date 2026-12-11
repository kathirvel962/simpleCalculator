package com.calculator.exception;

/**
 * Thrown when an expression attempts to divide by zero.
 */
public class DivisionByZeroException extends RuntimeException {

    public DivisionByZeroException(String message) {
        super(message);
    }
}
