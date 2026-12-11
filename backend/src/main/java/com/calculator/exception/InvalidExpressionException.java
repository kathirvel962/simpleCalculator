package com.calculator.exception;

/**
 * Thrown when a mathematical expression cannot be parsed or contains invalid syntax.
 */
public class InvalidExpressionException extends RuntimeException {

    public InvalidExpressionException(String message) {
        super(message);
    }
}
