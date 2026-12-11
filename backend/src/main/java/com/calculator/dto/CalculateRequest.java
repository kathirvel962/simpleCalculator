package com.calculator.dto;

/**
 * Request payload for evaluating a mathematical expression.
 */
public class CalculateRequest {

    private String expression;
    private String angleMode = "DEG";
    private Boolean saveToHistory = Boolean.TRUE;

    public CalculateRequest() {
    }

    public CalculateRequest(String expression, String angleMode) {
        this.expression = expression;
        this.angleMode = angleMode;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public String getAngleMode() {
        return angleMode;
    }

    public void setAngleMode(String angleMode) {
        this.angleMode = angleMode;
    }

    public Boolean getSaveToHistory() {
        return saveToHistory;
    }

    public void setSaveToHistory(Boolean saveToHistory) {
        this.saveToHistory = saveToHistory;
    }
}
