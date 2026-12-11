package com.calculator.dto;

import java.time.Instant;

/**
 * Represents a single calculation stored in the in-memory history.
 */
public class HistoryEntry {

    private String id;
    private String expression;
    private double result;
    private String formattedResult;
    private String angleMode;
    private Instant timestamp;

    public HistoryEntry() {
    }

    public HistoryEntry(String id, String expression, double result, String formattedResult, String angleMode, Instant timestamp) {
        this.id = id;
        this.expression = expression;
        this.result = result;
        this.formattedResult = formattedResult;
        this.angleMode = angleMode;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public double getResult() {
        return result;
    }

    public void setResult(double result) {
        this.result = result;
    }

    public String getFormattedResult() {
        return formattedResult;
    }

    public void setFormattedResult(String formattedResult) {
        this.formattedResult = formattedResult;
    }

    public String getAngleMode() {
        return angleMode;
    }

    public void setAngleMode(String angleMode) {
        this.angleMode = angleMode;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
