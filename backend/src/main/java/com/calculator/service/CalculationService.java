package com.calculator.service;

import com.calculator.dto.CalculationRequest;
import com.calculator.dto.CalculationResponse;
import com.calculator.entity.Calculation;
import com.calculator.exception.InvalidExpressionException;
import com.calculator.exception.ResourceNotFoundException;
import com.calculator.repository.CalculationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Service layer for persisting, retrieving, and deleting calculation history in MySQL.
 */
@Service
public class CalculationService {

    private static final MathContext DISPLAY_PRECISION = new MathContext(12, RoundingMode.HALF_UP);

    private static final Set<String> BINARY_OPERATIONS = Set.of(
            "ADD", "SUBTRACT", "MULTIPLY", "DIVIDE", "POWER"
    );

    private static final Set<String> VALID_OPERATIONS = Set.of(
            "ADD", "SUBTRACT", "MULTIPLY", "DIVIDE", "POWER",
            "PERCENT", "FACTORIAL", "SQUARE", "CUBE", "EXP", "RECIPROCAL",
            "SIN", "COS", "TAN", "ASIN", "ACOS", "ATAN",
            "LOG", "LN", "SQRT", "CBRT", "ABS", "EXPRESSION"
    );

    private final CalculationRepository calculationRepository;
    private final ExpressionEvaluator expressionEvaluator;

    public CalculationService(CalculationRepository calculationRepository) {
        this.calculationRepository = calculationRepository;
        this.expressionEvaluator = new ExpressionEvaluator();
    }

    /**
     * Validates and persists a calculation record in MySQL.
     */
    @Transactional
    public CalculationResponse saveCalculation(CalculationRequest request) {
        if (request == null) {
            throw new InvalidExpressionException("Calculation request body cannot be null.");
        }
        if (request.getOperation() == null || request.getOperation().isBlank()) {
            throw new InvalidExpressionException("Operation cannot be empty.");
        }

        String operation = request.getOperation().trim().toUpperCase(Locale.ROOT);
        if (!VALID_OPERATIONS.contains(operation)) {
            throw new InvalidExpressionException("Unsupported operation: '" + request.getOperation() + "'.");
        }

        AngleMode mode = AngleMode.fromString(request.getAngleMode());
        Double firstOperand = request.getFirstOperand();
        Double secondOperand = request.getSecondOperand();
        String expression = request.getExpression() != null ? request.getExpression().trim() : "";

        if (BINARY_OPERATIONS.contains(operation) && request.getResult() == null) {
            if (firstOperand == null || secondOperand == null) {
                throw new InvalidExpressionException(
                        "Both firstOperand and secondOperand are required for operation '" + operation + "'.");
            }
        }

        if (expression.isEmpty()) {
            expression = buildExpressionLabel(firstOperand, secondOperand, operation);
        }

        double evaluatedResult;
        if (request.getResult() != null) {
            evaluatedResult = request.getResult();
            if (!Double.isFinite(evaluatedResult)) {
                throw new InvalidExpressionException("Calculation result must be a finite number.");
            }
        } else {
            evaluatedResult = expressionEvaluator.evaluate(expression, mode);
        }

        String formattedResult = (request.getFormattedResult() != null && !request.getFormattedResult().isBlank())
                ? request.getFormattedResult().trim()
                : formatResult(evaluatedResult);

        double cleanResult = Double.parseDouble(formattedResult);
        if (cleanResult == 0.0) {
            cleanResult = 0.0;
        }

        Calculation entity = new Calculation(
                firstOperand,
                secondOperand,
                operation,
                expression,
                cleanResult,
                formattedResult,
                mode.name(),
                Instant.now()
        );

        Calculation saved = calculationRepository.save(entity);
        return toResponse(saved);
    }

    /**
     * Retrieves all saved calculations from MySQL, ordered newest first.
     */
    @Transactional(readOnly = true)
    public List<CalculationResponse> getAllCalculations() {
        return calculationRepository.findAllByOrderByCreatedAtDescIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Retrieves a single saved calculation by ID or throws ResourceNotFoundException.
     */
    @Transactional(readOnly = true)
    public CalculationResponse getCalculationById(Long id) {
        Calculation entity = calculationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Calculation not found with id: " + id));
        return toResponse(entity);
    }

    /**
     * Deletes a single calculation by ID or throws ResourceNotFoundException.
     */
    @Transactional
    public void deleteCalculationById(Long id) {
        if (!calculationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Calculation not found with id: " + id);
        }
        calculationRepository.deleteById(id);
    }

    /**
     * Clears all saved calculation records and returns how many rows were removed.
     */
    @Transactional
    public long clearAllCalculations() {
        long count = calculationRepository.count();
        calculationRepository.deleteAllInBatch();
        return count;
    }

    @Transactional(readOnly = true)
    public long countCalculations() {
        return calculationRepository.count();
    }

    String formatResult(double value) {
        if (value == 0.0) {
            return "0";
        }
        BigDecimal rounded = BigDecimal.valueOf(value)
                .round(DISPLAY_PRECISION)
                .stripTrailingZeros();

        if (rounded.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }

        double abs = Math.abs(rounded.doubleValue());
        if (abs >= 1e-9 && abs < 1e14) {
            return rounded.toPlainString();
        }
        return rounded.toString();
    }

    private String buildExpressionLabel(Double first, Double second, String operation) {
        String a = first != null ? formatResult(first) : "";
        String b = second != null ? formatResult(second) : "";
        return switch (operation) {
            case "ADD" -> a + " + " + b;
            case "SUBTRACT" -> a + " - " + b;
            case "MULTIPLY" -> a + " × " + b;
            case "DIVIDE" -> a + " ÷ " + b;
            case "POWER" -> a + "^" + b;
            case "SQUARE" -> a + "^2";
            case "CUBE" -> a + "^3";
            case "PERCENT" -> a + "%";
            case "FACTORIAL" -> a + "!";
            case "RECIPROCAL" -> "1/(" + a + ")";
            case "EXP" -> "e^(" + a + ")";
            case "SIN", "COS", "TAN", "LOG", "LN", "SQRT", "CBRT", "ABS" ->
                    operation.toLowerCase(Locale.ROOT) + "(" + a + ")";
            case "ASIN" -> "sin⁻¹(" + a + ")";
            case "ACOS" -> "cos⁻¹(" + a + ")";
            case "ATAN" -> "tan⁻¹(" + a + ")";
            default -> a.isEmpty() ? operation : a;
        };
    }

    private CalculationResponse toResponse(Calculation entity) {
        return new CalculationResponse(
                entity.getId(),
                entity.getFirstOperand(),
                entity.getSecondOperand(),
                entity.getOperation(),
                entity.getExpression(),
                entity.getResult(),
                entity.getFormattedResult(),
                entity.getAngleMode(),
                entity.getCreatedAt()
        );
    }
}
