package com.calculator.exception;

/**
 * Thrown when a mathematical operation receives an argument outside its valid domain.
 */
public class MathDomainException extends RuntimeException {

    public MathDomainException(String message) {
        super(message);
    }
}
