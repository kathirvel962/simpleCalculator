package com.calculator.dto;

/**
 * Request payload for persisting a calculation record to MySQL via /api/calculations.
 */
public class CalculationRequest {

    private Double firstOperand;
    private Double secondOperand;
    private String operation;
    private String expression;
    private Double result;
    private String formattedResult;
    private String angleMode = "DEG";

    public CalculationRequest() {
    }

    public CalculationRequest(
            Double firstOperand,
            Double secondOperand,
            String operation,
            String expression,
            Double result,
            String formattedResult,
            String angleMode) {
        this.firstOperand = firstOperand;
        this.secondOperand = secondOperand;
        this.operation = operation;
        this.expression = expression;
        this.result = result;
        this.formattedResult = formattedResult;
        this.angleMode = angleMode;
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

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public Double getResult() {
        return result;
    }

    public void setResult(Double result) {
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
}
