package com.calculator.service;

import com.calculator.exception.DivisionByZeroException;
import com.calculator.exception.InvalidExpressionException;
import com.calculator.exception.MathDomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExpressionEvaluatorTest {

    private final ExpressionEvaluator evaluator = new ExpressionEvaluator();

    @Test
    void testBasicArithmeticAndPrecedence() {
        assertEquals(14.0, evaluator.evaluate("2 + 3 * 4", AngleMode.DEG), 1e-9);
        assertEquals(20.0, evaluator.evaluate("(2 + 3) * 4", AngleMode.DEG), 1e-9);
        assertEquals(2.5, evaluator.evaluate("10 / 4", AngleMode.DEG), 1e-9);
        assertEquals(0.3, evaluator.evaluate("0.1 + 0.2", AngleMode.DEG), 1e-9);
        assertEquals(5.0, evaluator.evaluate("-5 + 10", AngleMode.DEG), 1e-9);
        assertEquals(30.0, evaluator.evaluate("200 * 15%", AngleMode.DEG), 1e-9);
        assertEquals(0.5, evaluator.evaluate("50%", AngleMode.DEG), 1e-9);
    }

    @Test
    void testTrigonometryInDegMode() {
        assertEquals(0.5, evaluator.evaluate("sin(30)", AngleMode.DEG), 1e-9);
        assertEquals(0.5, evaluator.evaluate("cos(60)", AngleMode.DEG), 1e-9);
        assertEquals(1.0, evaluator.evaluate("tan(45)", AngleMode.DEG), 1e-9);
        assertEquals(0.0, evaluator.evaluate("sin(180)", AngleMode.DEG), 1e-9);
        assertEquals(0.0, evaluator.evaluate("cos(90)", AngleMode.DEG), 1e-9);

        assertEquals(30.0, evaluator.evaluate("sin⁻¹(0.5)", AngleMode.DEG), 1e-9);
        assertEquals(60.0, evaluator.evaluate("acos(0.5)", AngleMode.DEG), 1e-9);
        assertEquals(45.0, evaluator.evaluate("atan(1)", AngleMode.DEG), 1e-9);
    }

    @Test
    void testTrigonometryInRadMode() {
        assertEquals(1.0, evaluator.evaluate("sin(pi / 2)", AngleMode.RAD), 1e-9);
        assertEquals(-1.0, evaluator.evaluate("cos(π)", AngleMode.RAD), 1e-9);
        assertEquals(1.0, evaluator.evaluate("tan(pi / 4)", AngleMode.RAD), 1e-9);

        assertEquals(Math.PI / 6.0, evaluator.evaluate("asin(0.5)", AngleMode.RAD), 1e-9);
        assertEquals(Math.PI / 3.0, evaluator.evaluate("cos⁻¹(0.5)", AngleMode.RAD), 1e-9);
        assertEquals(Math.PI / 4.0, evaluator.evaluate("tan⁻¹(1)", AngleMode.RAD), 1e-9);
    }

    @Test
    void testScientificFunctionsAndConstants() {
        assertEquals(2.0, evaluator.evaluate("log(100)", AngleMode.DEG), 1e-9);
        assertEquals(1.0, evaluator.evaluate("ln(e)", AngleMode.DEG), 1e-9);
        assertEquals(5.0, evaluator.evaluate("√(25)", AngleMode.DEG), 1e-9);
        assertEquals(-2.0, evaluator.evaluate("∛(-8)", AngleMode.DEG), 1e-9);
        assertEquals(16.0, evaluator.evaluate("4^2", AngleMode.DEG), 1e-9);
        assertEquals(27.0, evaluator.evaluate("3^3", AngleMode.DEG), 1e-9);
        assertEquals(512.0, evaluator.evaluate("2^3^2", AngleMode.DEG), 1e-9);
        assertEquals(120.0, evaluator.evaluate("5!", AngleMode.DEG), 1e-9);
        assertEquals(1.0, evaluator.evaluate("0!", AngleMode.DEG), 1e-9);
        assertEquals(Math.exp(2.0), evaluator.evaluate("e^2", AngleMode.DEG), 1e-9);
        assertEquals(Math.exp(2.0), evaluator.evaluate("exp(2)", AngleMode.DEG), 1e-9);
        assertEquals(0.25, evaluator.evaluate("1/(4)", AngleMode.DEG), 1e-9);
        assertEquals(2.0 * Math.PI, evaluator.evaluate("2π", AngleMode.DEG), 1e-9);
        assertEquals(2.0 * Math.E + 3.0, evaluator.evaluate("2e+3", AngleMode.DEG), 1e-9);
    }

    @Test
    void testDivisionByZeroThrowsException() {
        assertThrows(DivisionByZeroException.class, () -> evaluator.evaluate("10 / 0", AngleMode.DEG));
        assertThrows(DivisionByZeroException.class, () -> evaluator.evaluate("5 / (3 - 3)", AngleMode.DEG));
        assertThrows(DivisionByZeroException.class, () -> evaluator.evaluate("0^-2", AngleMode.DEG));
    }

    @Test
    void testDomainErrorsThrowMathDomainException() {
        assertThrows(MathDomainException.class, () -> evaluator.evaluate("(-5)!", AngleMode.DEG));
        assertThrows(MathDomainException.class, () -> evaluator.evaluate("2.5!", AngleMode.DEG));
        assertThrows(MathDomainException.class, () -> evaluator.evaluate("sqrt(-9)", AngleMode.DEG));
        assertThrows(MathDomainException.class, () -> evaluator.evaluate("log(0)", AngleMode.DEG));
        assertThrows(MathDomainException.class, () -> evaluator.evaluate("ln(-2)", AngleMode.DEG));
        assertThrows(MathDomainException.class, () -> evaluator.evaluate("asin(1.5)", AngleMode.DEG));
        assertThrows(MathDomainException.class, () -> evaluator.evaluate("tan(90)", AngleMode.DEG));
    }

    @Test
    void testInvalidExpressionsThrowInvalidExpressionException() {
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("", AngleMode.DEG));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("2 + * 3", AngleMode.DEG));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("(2 + 3", AngleMode.DEG));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("2 + 3)", AngleMode.DEG));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("()", AngleMode.DEG));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("unknown(5)", AngleMode.DEG));
    }
}
