package com.calculator.service;

import com.calculator.exception.DivisionByZeroException;
import com.calculator.exception.InvalidExpressionException;
import com.calculator.exception.MathDomainException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Safe recursive-descent mathematical expression parser and evaluator.
 * Supports basic arithmetic, scientific functions, constants, parentheses,
 * implicit multiplication, and DEG/RAD trigonometric modes without using eval().
 */
public class ExpressionEvaluator {

    private static final int MAX_EXPRESSION_LENGTH = 500;
    private static final int MAX_FACTORIAL = 170;
    private static final double EPSILON = 1e-12;

    private static final Set<String> FUNCTIONS = Set.of(
            "sin", "cos", "tan",
            "asin", "acos", "atan",
            "arcsin", "arccos", "arctan",
            "log", "ln", "sqrt", "cbrt", "exp", "abs"
    );

    private static final Set<String> CONSTANTS = Set.of("pi", "e");

    private enum TokenType {
        NUMBER,
        CONSTANT,
        FUNCTION,
        PLUS,
        MINUS,
        MULTIPLY,
        DIVIDE,
        POWER,
        FACTORIAL,
        PERCENT,
        LPAREN,
        RPAREN
    }

    private record Token(TokenType type, String text, double numericValue) {
    }

    /**
     * Evaluates a mathematical expression using the specified angle mode.
     *
     * @param rawExpression the expression string to evaluate
     * @param angleMode     DEG or RAD for trigonometric calculations
     * @return the evaluated finite double value
     */
    public double evaluate(String rawExpression, AngleMode angleMode) {
        if (rawExpression == null || rawExpression.isBlank()) {
            throw new InvalidExpressionException("Expression cannot be empty.");
        }
        if (rawExpression.length() > MAX_EXPRESSION_LENGTH) {
            throw new InvalidExpressionException(
                    "Expression is too long (maximum " + MAX_EXPRESSION_LENGTH + " characters).");
        }

        String normalized = preprocess(rawExpression);
        List<Token> tokens = tokenize(normalized);
        if (tokens.isEmpty()) {
            throw new InvalidExpressionException("Expression cannot be empty.");
        }

        Parser parser = new Parser(tokens, angleMode);
        double result = parser.parse();

        if (Double.isNaN(result) || Double.isInfinite(result)) {
            throw new MathDomainException("Result is undefined or exceeds numeric range.");
        }
        return result == 0.0 ? 0.0 : result;
    }

    private String preprocess(String raw) {
        String s = raw.trim()
                .replace('×', '*')
                .replace('÷', '/')
                .replace('−', '-')
                .replace("sin⁻¹", "asin")
                .replace("cos⁻¹", "acos")
                .replace("tan⁻¹", "atan")
                .replace("SIN⁻¹", "asin")
                .replace("COS⁻¹", "acos")
                .replace("TAN⁻¹", "atan");
        // Support textual inverse trig like sin^-1(...)
        s = s.replaceAll("(?i)sin\\^-1", "asin")
             .replaceAll("(?i)cos\\^-1", "acos")
             .replaceAll("(?i)tan\\^-1", "atan");
        return s;
    }

    private List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        int n = input.length();

        while (i < n) {
            char ch = input.charAt(i);

            if (Character.isWhitespace(ch)) {
                i++;
                continue;
            }

            // Number literal (digits or leading '.')
            if (Character.isDigit(ch) || ch == '.') {
                int start = i;
                boolean seenDot = false;
                int digitCount = 0;

                while (i < n) {
                    char c = input.charAt(i);
                    if (Character.isDigit(c)) {
                        digitCount++;
                        i++;
                    } else if (c == '.' && !seenDot) {
                        seenDot = true;
                        i++;
                    } else {
                        break;
                    }
                }

                if (digitCount == 0) {
                    throw new InvalidExpressionException("Invalid decimal point at position " + start + ".");
                }

                // Support uppercase scientific notation such as 1.5E-7 or 2E10
                // (lowercase 'e' is reserved for Euler's constant so expressions like 2e+3 work naturally)
                if (i < n && input.charAt(i) == 'E') {
                    int expPos = i + 1;
                    if (expPos < n && (input.charAt(expPos) == '+' || input.charAt(expPos) == '-')) {
                        expPos++;
                    }
                    int expDigitsStart = expPos;
                    while (expPos < n && Character.isDigit(input.charAt(expPos))) {
                        expPos++;
                    }
                    if (expPos > expDigitsStart) {
                        i = expPos;
                    }
                }

                String numStr = input.substring(start, i);
                try {
                    double value = Double.parseDouble(numStr);
                    tokens.add(new Token(TokenType.NUMBER, numStr, value));
                } catch (NumberFormatException ex) {
                    throw new InvalidExpressionException("Invalid number format: '" + numStr + "'.");
                }
                continue;
            }

            // Unicode scientific symbols
            if (ch == 'π') {
                tokens.add(new Token(TokenType.CONSTANT, "pi", Math.PI));
                i++;
                continue;
            }
            if (ch == '√') {
                tokens.add(new Token(TokenType.FUNCTION, "sqrt", 0.0));
                i++;
                continue;
            }
            if (ch == '∛') {
                tokens.add(new Token(TokenType.FUNCTION, "cbrt", 0.0));
                i++;
                continue;
            }

            // Identifiers (functions and constants)
            if (Character.isLetter(ch)) {
                int start = i;
                while (i < n && Character.isLetter(input.charAt(i))) {
                    i++;
                }
                String ident = input.substring(start, i).toLowerCase(Locale.ROOT);
                if (FUNCTIONS.contains(ident)) {
                    tokens.add(new Token(TokenType.FUNCTION, ident, 0.0));
                } else if (CONSTANTS.contains(ident)) {
                    double val = ident.equals("pi") ? Math.PI : Math.E;
                    tokens.add(new Token(TokenType.CONSTANT, ident, val));
                } else {
                    throw new InvalidExpressionException("Unknown function or constant: '" + ident + "'.");
                }
                continue;
            }

            // Operators and delimiters
            switch (ch) {
                case '+' -> tokens.add(new Token(TokenType.PLUS, "+", 0.0));
                case '-' -> tokens.add(new Token(TokenType.MINUS, "-", 0.0));
                case '*' -> tokens.add(new Token(TokenType.MULTIPLY, "*", 0.0));
                case '/' -> tokens.add(new Token(TokenType.DIVIDE, "/", 0.0));
                case '^' -> tokens.add(new Token(TokenType.POWER, "^", 0.0));
                case '!' -> tokens.add(new Token(TokenType.FACTORIAL, "!", 0.0));
                case '%' -> tokens.add(new Token(TokenType.PERCENT, "%", 0.0));
                case '(' -> tokens.add(new Token(TokenType.LPAREN, "(", 0.0));
                case ')' -> tokens.add(new Token(TokenType.RPAREN, ")", 0.0));
                default -> throw new InvalidExpressionException("Unexpected character: '" + ch + "'.");
            }
            i++;
        }

        return tokens;
    }

    private static class Parser {
        private final List<Token> tokens;
        private final AngleMode angleMode;
        private int pos = 0;

        Parser(List<Token> tokens, AngleMode angleMode) {
            this.tokens = tokens;
            this.angleMode = angleMode;
        }

        double parse() {
            double value = parseExpression();
            if (pos < tokens.size()) {
                Token unexpected = tokens.get(pos);
                if (unexpected.type == TokenType.RPAREN) {
                    throw new InvalidExpressionException("Unmatched closing parenthesis ')'.");
                }
                throw new InvalidExpressionException("Unexpected token: '" + unexpected.text + "'.");
            }
            return value;
        }

        // expression := term ( ('+' | '-') term )*
        private double parseExpression() {
            double left = parseTerm();
            while (pos < tokens.size()) {
                TokenType type = peek().type;
                if (type == TokenType.PLUS) {
                    pos++;
                    left += parseTerm();
                } else if (type == TokenType.MINUS) {
                    pos++;
                    left -= parseTerm();
                } else {
                    break;
                }
            }
            return left;
        }

        // term := unary ( ('*' | '/' | implicit-mul) unary )*
        private double parseTerm() {
            double left = parseUnary();
            while (pos < tokens.size()) {
                TokenType type = peek().type;
                if (type == TokenType.MULTIPLY) {
                    pos++;
                    left *= parseUnary();
                } else if (type == TokenType.DIVIDE) {
                    pos++;
                    double divisor = parseUnary();
                    if (divisor == 0.0) {
                        throw new DivisionByZeroException("Division by zero is not allowed.");
                    }
                    left /= divisor;
                } else if (startsImplicitFactor(type)) {
                    left *= parseUnary();
                } else {
                    break;
                }
            }
            return left;
        }

        private boolean startsImplicitFactor(TokenType type) {
            return type == TokenType.LPAREN
                    || type == TokenType.CONSTANT
                    || type == TokenType.FUNCTION
                    || type == TokenType.NUMBER;
        }

        // unary := ('+' | '-') unary | power
        private double parseUnary() {
            if (pos < tokens.size()) {
                TokenType type = peek().type;
                if (type == TokenType.PLUS) {
                    pos++;
                    return parseUnary();
                }
                if (type == TokenType.MINUS) {
                    pos++;
                    return -parseUnary();
                }
            }
            return parsePower();
        }

        // power := postfix ( '^' unary )?
        private double parsePower() {
            double base = parsePostfix();
            if (pos < tokens.size() && peek().type == TokenType.POWER) {
                pos++;
                double exponent = parseUnary();
                if (base == 0.0 && exponent < 0.0) {
                    throw new DivisionByZeroException("Cannot raise zero to a negative power (division by zero).");
                }
                if (base < 0.0 && Math.abs(exponent - Math.rint(exponent)) > EPSILON) {
                    throw new MathDomainException("Cannot raise a negative number to a fractional power.");
                }
                double result = Math.pow(base, exponent);
                if (Double.isInfinite(result) || Double.isNaN(result)) {
                    throw new MathDomainException("Exponentiation result is undefined or exceeds numeric range.");
                }
                return result;
            }
            return base;
        }

        // postfix := primary ( '!' | '%' )*
        private double parsePostfix() {
            double value = parsePrimary();
            while (pos < tokens.size()) {
                TokenType type = peek().type;
                if (type == TokenType.FACTORIAL) {
                    pos++;
                    value = computeFactorial(value);
                } else if (type == TokenType.PERCENT) {
                    pos++;
                    value = value / 100.0;
                } else {
                    break;
                }
            }
            return value;
        }

        // primary := NUMBER | CONSTANT | FUNCTION '(' expression ')' | FUNCTION unary | '(' expression ')'
        private double parsePrimary() {
            if (pos >= tokens.size()) {
                throw new InvalidExpressionException("Unexpected end of expression.");
            }

            Token token = peek();
            switch (token.type) {
                case NUMBER, CONSTANT -> {
                    pos++;
                    return token.numericValue;
                }
                case LPAREN -> {
                    pos++;
                    if (pos < tokens.size() && peek().type == TokenType.RPAREN) {
                        throw new InvalidExpressionException("Empty parentheses '()' are not allowed.");
                    }
                    double inner = parseExpression();
                    if (pos >= tokens.size() || peek().type != TokenType.RPAREN) {
                        throw new InvalidExpressionException("Missing closing parenthesis ')'.");
                    }
                    pos++;
                    return inner;
                }
                case FUNCTION -> {
                    pos++;
                    double arg;
                    if (pos < tokens.size() && peek().type == TokenType.LPAREN) {
                        pos++;
                        if (pos < tokens.size() && peek().type == TokenType.RPAREN) {
                            throw new InvalidExpressionException(
                                    "Function '" + token.text + "()' requires an argument.");
                        }
                        arg = parseExpression();
                        if (pos >= tokens.size() || peek().type != TokenType.RPAREN) {
                            throw new InvalidExpressionException(
                                    "Missing closing parenthesis ')' for function '" + token.text + "'.");
                        }
                        pos++;
                    } else {
                        // Allow shorthand like √9 or sin 30
                        arg = parseUnary();
                    }
                    return applyFunction(token.text, arg);
                }
                default -> throw new InvalidExpressionException(
                        "Expected a number or expression near '" + token.text + "'.");
            }
        }

        private double applyFunction(String name, double arg) {
            return switch (name) {
                case "sin" -> cleanTrig(Math.sin(toRadians(arg)));
                case "cos" -> cleanTrig(Math.cos(toRadians(arg)));
                case "tan" -> {
                    double rad = toRadians(arg);
                    if (Math.abs(Math.cos(rad)) < EPSILON) {
                        throw new MathDomainException(
                                angleMode == AngleMode.DEG
                                        ? "Tangent is undefined at 90° + k·180°."
                                        : "Tangent is undefined at π/2 + k·π.");
                    }
                    yield cleanTrig(Math.tan(rad));
                }
                case "asin", "arcsin" -> {
                    validateInverseTrigDomain(arg, "sin⁻¹");
                    double clamped = Math.max(-1.0, Math.min(1.0, arg));
                    yield fromRadians(Math.asin(clamped));
                }
                case "acos", "arccos" -> {
                    validateInverseTrigDomain(arg, "cos⁻¹");
                    double clamped = Math.max(-1.0, Math.min(1.0, arg));
                    yield fromRadians(Math.acos(clamped));
                }
                case "atan", "arctan" -> fromRadians(Math.atan(arg));
                case "log" -> {
                    if (arg <= 0.0) {
                        throw new MathDomainException("Logarithm (log) is only defined for positive numbers.");
                    }
                    yield Math.log10(arg);
                }
                case "ln" -> {
                    if (arg <= 0.0) {
                        throw new MathDomainException("Natural logarithm (ln) is only defined for positive numbers.");
                    }
                    yield Math.log(arg);
                }
                case "sqrt" -> {
                    if (arg < 0.0) {
                        throw new MathDomainException("Square root of a negative number is not a real number.");
                    }
                    yield Math.sqrt(arg);
                }
                case "cbrt" -> Math.cbrt(arg);
                case "exp" -> {
                    double res = Math.exp(arg);
                    if (Double.isInfinite(res)) {
                        throw new MathDomainException("Exponential result exceeds numeric range.");
                    }
                    yield res;
                }
                case "abs" -> Math.abs(arg);
                default -> throw new InvalidExpressionException("Unsupported function: '" + name + "'.");
            };
        }

        private void validateInverseTrigDomain(double arg, String label) {
            if (arg < -1.0 - EPSILON || arg > 1.0 + EPSILON) {
                throw new MathDomainException(label + " input must be between -1 and 1.");
            }
        }

        private double toRadians(double value) {
            return angleMode == AngleMode.DEG ? Math.toRadians(value) : value;
        }

        private double fromRadians(double radians) {
            return angleMode == AngleMode.DEG ? Math.toDegrees(radians) : radians;
        }

        private double cleanTrig(double value) {
            return Math.abs(value) < EPSILON ? 0.0 : value;
        }

        private double computeFactorial(double value) {
            if (value < 0.0) {
                throw new MathDomainException("Factorial is not defined for negative numbers.");
            }
            if (Math.abs(value - Math.rint(value)) > EPSILON) {
                throw new MathDomainException("Factorial is only defined for non-negative integers.");
            }
            long n = Math.round(value);
            if (n > MAX_FACTORIAL) {
                throw new MathDomainException("Factorial input exceeds maximum supported value (" + MAX_FACTORIAL + ").");
            }
            double acc = 1.0;
            for (long k = 2; k <= n; k++) {
                acc *= k;
            }
            return acc;
        }

        private Token peek() {
            return tokens.get(pos);
        }
    }
}
