package com.calculator.service;

import com.calculator.exception.InvalidExpressionException;

/**
 * Supported angle units for trigonometric and inverse-trigonometric calculations.
 */
public enum AngleMode {
    DEG,
    RAD;

    /**
     * Parses an angle mode string case-insensitively, defaulting to DEG when null or blank.
     */
    public static AngleMode fromString(String value) {
        if (value == null || value.isBlank()) {
            return DEG;
        }
        try {
            return AngleMode.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidExpressionException("Unsupported angle mode: '" + value + "'. Use DEG or RAD.");
        }
    }
}
