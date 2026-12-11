package com.calculator.dto;

import java.time.Instant;

/**
 * Response payload containing the evaluated result and extracted operation metadata.
 */
public class CalculateResponse {

    private String expression;
    private Double firstOperand;
    private Double secondOperand;
    private String operation;
    private double result;
    private String formattedResult;
    private String angleMode;
    private Instant timestamp;

    public CalculateResponse() {
    }

    public CalculateResponse(String expression, double result, String formattedResult, String angleMode, Instant timestamp) {
        this.expression = expression;
        this.result = result;
        this.formattedResult = formattedResult;
        this.angleMode = angleMode;
        this.timestamp = timestamp;
    }

    public CalculateResponse(
            String expression,
            Double firstOperand,
            Double secondOperand,
            String operation,
            double result,
            String formattedResult,
            String angleMode,
            Instant timestamp) {
        this.expression = expression;
        this.firstOperand = firstOperand;
        this.secondOperand = secondOperand;
        this.operation = operation;
        this.result = result;
        this.formattedResult = formattedResult;
        this.angleMode = angleMode;
        this.timestamp = timestamp;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public Double getFirstOperand() {
        return firstOperand;
    }

    public void setFirstOperand(Double firstOperand) {
        this.firstOperand = firstOperand;
    }

    public Double getSecondOperand() {
        return secondOperand;
    }

    public void setSecondOperand(Double secondOperand) {
        this.secondOperand = secondOperand;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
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
