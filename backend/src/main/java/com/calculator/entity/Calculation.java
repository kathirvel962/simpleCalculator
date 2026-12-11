package com.calculator.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * JPA entity representing a persisted scientific calculation in MySQL.
 */
@Entity
@Table(name = "calculations")
public class Calculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_operand")
    private Double firstOperand;

    @Column(name = "second_operand")
    private Double secondOperand;

    @Column(name = "operation", nullable = false, length = 50)
    private String operation;

    @Column(name = "expression", length = 500)
    private String expression;

    @Column(name = "result", nullable = false)
    private Double result;

    @Column(name = "formatted_result", nullable = false, length = 64)
    private String formattedResult;

    @Column(name = "angle_mode", nullable = false, length = 10)
    private String angleMode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Calculation() {
    }

    public Calculation(
            Double firstOperand,
            Double secondOperand,
            String operation,
            String expression,
            Double result,
            String formattedResult,
            String angleMode,
            Instant createdAt) {
        this.firstOperand = firstOperand;
        this.secondOperand = secondOperand;
        this.operation = operation;
        this.expression = expression;
        this.result = result;
        this.formattedResult = formattedResult;
        this.angleMode = angleMode;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
