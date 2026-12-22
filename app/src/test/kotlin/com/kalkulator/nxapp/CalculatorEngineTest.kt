package com.kalkulator.nxapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun evaluatesPrecedence() {
        assertEquals(7.0, CalculatorEngine.evaluate("1+2*3"), 1e-9)
        assertEquals(9.0, CalculatorEngine.evaluate("(1+2)*3"), 1e-9)
        assertEquals(2.0, CalculatorEngine.evaluate("10/5"), 1e-9)
        assertEquals(-3.0, CalculatorEngine.evaluate("2-5"), 1e-9)
    }

    @Test
    fun handlesDecimalsAndPercent() {
        assertEquals(2.5, CalculatorEngine.evaluate("1.5+1"), 1e-9)
        assertEquals(0.5, CalculatorEngine.evaluate("50%"), 1e-9)
    }

    @Test
    fun rejectsInvalidExpressions() {
        assertNull(CalculatorEngine.formatResult("1+"))
        assertNull(CalculatorEngine.formatResult("(1+2"))
        assertNull(CalculatorEngine.formatResult("1/0"))
        assertNull(CalculatorEngine.formatResult(""))
    }

    @Test
    fun formatsResultsCleanly() {
        assertEquals("4", CalculatorEngine.formatResult("2+2"))
        assertEquals("0.5", CalculatorEngine.formatResult("1/2"))
        assertEquals("100", CalculatorEngine.formatResult("10*10"))
    }

    @Test
    fun evaluatesFunctions() {
        assertEquals(0.5, CalculatorEngine.evaluate("sin(30)"), 1e-9)
        assertEquals(0.0, CalculatorEngine.evaluate("cos(90)"), 1e-9)
        assertEquals(1.0, CalculatorEngine.evaluate("tan(45)"), 1e-9)
        assertEquals(2.0, CalculatorEngine.evaluate("log(100)"), 1e-9)
        assertEquals(1.0, CalculatorEngine.evaluate("ln(2.718281828459045)"), 1e-9)
        // The argument takes the whole parenthesised group, not just the first number.
        assertEquals(1.0, CalculatorEngine.evaluate("sin(30+60)"), 1e-9)
    }

    @Test
    fun supportsImplicitMultiplication() {
        assertEquals(Math.PI * 2, CalculatorEngine.evaluate("2π"), 1e-9)
        assertEquals(8.0, CalculatorEngine.evaluate("2(3+1)"), 1e-9)
        assertEquals(3.0, CalculatorEngine.evaluate("2√2.25"), 1e-9)
    }

    @Test
    fun rejectsUnknownFunctions() {
        assertNull(CalculatorEngine.formatResult("foo(2)"))
        assertNull(CalculatorEngine.formatResult("sin("))
        assertNull(CalculatorEngine.formatResult("ln(0)"))
    }
}
