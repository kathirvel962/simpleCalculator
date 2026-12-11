package com.calculator.service;

import com.calculator.dto.CalculateRequest;
import com.calculator.dto.CalculateResponse;
import com.calculator.dto.CalculationRequest;
import com.calculator.dto.CalculationResponse;
import com.calculator.dto.HealthResponse;
import com.calculator.dto.HistoryEntry;
import com.calculator.exception.InvalidExpressionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Core calculator service handling expression evaluation, formatting,
 * and delegating calculation history persistence to MySQL via CalculationService.
 */
@Service
public class CalculatorService {

    private final ExpressionEvaluator evaluator;
    private final CalculationService calculationService;
    private final int maxHistorySize;

    public CalculatorService(
            CalculationService calculationService,
            @Value("${app.calculator.history-max-size:100}") int maxHistorySize) {
        this.evaluator = new ExpressionEvaluator();
        this.calculationService = calculationService;
        this.maxHistorySize = Math.max(1, maxHistorySize);
    }

    /**
     * Evaluates the requested mathematical expression, formats the result,
     * and persists it in MySQL unless saveToHistory is explicitly false.
     */
    public CalculateResponse calculate(CalculateRequest request) {
        if (request == null || request.getExpression() == null || request.getExpression().isBlank()) {
            throw new InvalidExpressionException("Expression cannot be empty.");
        }

        AngleMode mode = AngleMode.fromString(request.getAngleMode());
        String trimmedExpression = request.getExpression().trim();

        double rawResult = evaluator.evaluate(trimmedExpression, mode);
        String formattedResult = calculationService.formatResult(rawResult);
        double cleanResult = Double.parseDouble(formattedResult);
        if (cleanResult == 0.0) {
            cleanResult = 0.0;
        }
        Instant now = Instant.now();

        ExpressionMetadataExtractor.Metadata metadata = ExpressionMetadataExtractor.extract(trimmedExpression);

        boolean shouldSave = request.getSaveToHistory() == null || Boolean.TRUE.equals(request.getSaveToHistory());
        if (shouldSave) {
            CalculationResponse saved = calculationService.saveCalculation(new CalculationRequest(
                    metadata.firstOperand(),
                    metadata.secondOperand(),
                    metadata.operation(),
                    trimmedExpression,
                    cleanResult,
                    formattedResult,
                    mode.name()
            ));
            now = saved.getTimestamp();
        }

        return new CalculateResponse(
                trimmedExpression,
                metadata.firstOperand(),
                metadata.secondOperand(),
                metadata.operation(),
                cleanResult,
                formattedResult,
                mode.name(),
                now
        );
    }

    /**
     * Returns persisted calculation history entries, newest first (preserving legacy /api/calculator/history).
     */
    public List<HistoryEntry> getHistory() {
        return calculationService.getAllCalculations()
                .stream()
                .limit(maxHistorySize)
                .map(calc -> new HistoryEntry(
                        String.valueOf(calc.getId()),
                        calc.getExpression(),
                        calc.getResult(),
                        calc.getFormattedResult(),
                        calc.getAngleMode(),
                        calc.getTimestamp()
                ))
                .toList();
    }

    /**
     * Clears all persisted calculation history entries and returns the count removed.
     */
    public int clearHistory() {
        return (int) calculationService.clearAllCalculations();
    }

    /**
     * Builds the backend health status payload including persisted history count.
     */
    public HealthResponse getHealth() {
        int count = (int) calculationService.countCalculations();
        return new HealthResponse("UP", "scientific-calculator-backend", Instant.now(), count);
    }

    String formatResult(double value) {
        return calculationService.formatResult(value);
    }
}
