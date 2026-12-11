package com.calculator.service;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts structured operand and operation metadata from simple calculator expressions
 * for persistence in the MySQL calculations table.
 */
final class ExpressionMetadataExtractor {

    private static final String NUMBER_REGEX = "([+-]?(?:\\d+\\.?\\d*|\\.\\d+)|pi|π|e)";
    private static final Pattern RECIPROCAL_PATTERN =
            Pattern.compile("^1\\s*[÷/]\\s*\\(?" + NUMBER_REGEX + "\\)?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern EXP_PATTERN =
            Pattern.compile("^(?:e\\^|exp)\\s*\\(?" + NUMBER_REGEX + "\\)?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern FUNC_PATTERN =
            Pattern.compile("^(sin⁻¹|cos⁻¹|tan⁻¹|arcsin|arccos|arctan|asin|acos|atan|sin|cos|tan|log|ln|sqrt|cbrt|√|∛)\\s*\\(?" + NUMBER_REGEX + "\\)?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern FACTORIAL_PATTERN =
            Pattern.compile("^\\(?" + NUMBER_REGEX + "\\)?\\s*!$");
    private static final Pattern PERCENT_PATTERN =
            Pattern.compile("^\\(?" + NUMBER_REGEX + "\\)?\\s*%$");
    private static final Pattern BINARY_PATTERN =
            Pattern.compile("^\\(?" + NUMBER_REGEX + "\\)?\\s*([+\\-*×/÷^])\\s*\\(?" + NUMBER_REGEX + "\\)?$");

    record Metadata(Double firstOperand, Double secondOperand, String operation) {
    }

    private ExpressionMetadataExtractor() {
    }

    static Metadata extract(String rawExpression) {
        if (rawExpression == null || rawExpression.isBlank()) {
            return new Metadata(null, null, "EXPRESSION");
        }
        String trimmed = rawExpression.trim();

        Matcher reciprocalMatcher = RECIPROCAL_PATTERN.matcher(trimmed);
        if (reciprocalMatcher.matches()) {
            Double operand = parseNumericOrConstant(reciprocalMatcher.group(1));
            if (operand != null) {
                return new Metadata(operand, null, "RECIPROCAL");
            }
        }

        Matcher expMatcher = EXP_PATTERN.matcher(trimmed);
        if (expMatcher.matches()) {
            Double operand = parseNumericOrConstant(expMatcher.group(1));
            if (operand != null) {
                return new Metadata(operand, null, "EXP");
            }
        }

        Matcher funcMatcher = FUNC_PATTERN.matcher(trimmed);
        if (funcMatcher.matches()) {
            String func = normalizeFunctionName(funcMatcher.group(1));
            Double operand = parseNumericOrConstant(funcMatcher.group(2));
            if (operand != null) {
                return new Metadata(operand, null, func);
            }
        }

        Matcher factMatcher = FACTORIAL_PATTERN.matcher(trimmed);
        if (factMatcher.matches()) {
            Double operand = parseNumericOrConstant(factMatcher.group(1));
            if (operand != null) {
                return new Metadata(operand, null, "FACTORIAL");
            }
        }

        Matcher pctMatcher = PERCENT_PATTERN.matcher(trimmed);
        if (pctMatcher.matches()) {
            Double operand = parseNumericOrConstant(pctMatcher.group(1));
            if (operand != null) {
                return new Metadata(operand, null, "PERCENT");
            }
        }

        Matcher binaryMatcher = BINARY_PATTERN.matcher(trimmed);
        if (binaryMatcher.matches()) {
            Double first = parseNumericOrConstant(binaryMatcher.group(1));
            String opSymbol = binaryMatcher.group(2);
            Double second = parseNumericOrConstant(binaryMatcher.group(3));
            if (first != null && second != null) {
                if ("^".equals(opSymbol) && second == 2.0) {
                    return new Metadata(first, null, "SQUARE");
                }
                if ("^".equals(opSymbol) && second == 3.0) {
                    return new Metadata(first, null, "CUBE");
                }
                return new Metadata(first, second, mapBinaryOperator(opSymbol));
            }
        }

        return new Metadata(null, null, "EXPRESSION");
    }

    private static String normalizeFunctionName(String rawFunc) {
        String lower = rawFunc.toLowerCase(Locale.ROOT);
        return switch (lower) {
            case "sin⁻¹", "arcsin", "asin" -> "ASIN";
            case "cos⁻¹", "arccos", "acos" -> "ACOS";
            case "tan⁻¹", "arctan", "atan" -> "ATAN";
            case "√", "sqrt" -> "SQRT";
            case "∛", "cbrt" -> "CBRT";
            default -> lower.toUpperCase(Locale.ROOT);
        };
    }

    private static String mapBinaryOperator(String symbol) {
        return switch (symbol) {
            case "+" -> "ADD";
            case "-" -> "SUBTRACT";
            case "*", "×" -> "MULTIPLY";
            case "/", "÷" -> "DIVIDE";
            case "^" -> "POWER";
            default -> "EXPRESSION";
        };
    }

    private static Double parseNumericOrConstant(String token) {
        if (token == null) {
            return null;
        }
        String lower = token.toLowerCase(Locale.ROOT);
        if ("pi".equals(lower) || "π".equals(token)) {
            return Math.PI;
        }
        if ("e".equals(lower)) {
            return Math.E;
        }
        try {
            double val = Double.parseDouble(token);
            return Double.isFinite(val) ? val : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
