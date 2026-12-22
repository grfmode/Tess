package com.kalkulator.nxapp

import java.math.BigDecimal
import java.math.MathContext

/**
 * Evaluates the arithmetic expressions typed on the calculator keypad.
 * Supports + - * /, parentheses, decimals, a trailing percent sign, the constants π and √,
 * powers with ^, implicit multiplication (2π, 2(3+1)) and the functions sin, cos, tan, log, ln.
 * Trigonometric functions take degrees, like a phone calculator.
 */
object CalculatorEngine {

    private val DISPLAY_CONTEXT = MathContext(12)

    private val FUNCTIONS = setOf("sin", "cos", "tan", "log", "ln")

    fun evaluate(expression: String): Double {
        val parser = Parser(expression)
        val value = parser.parseExpression()
        parser.skipSpaces()
        if (!parser.atEnd()) {
            throw IllegalArgumentException("Unexpected '" + parser.current() + "'")
        }
        return value
    }

    /** Formatted result of [expression], or null when it is incomplete or invalid. */
    fun formatResult(expression: String): String? {
        if (expression.isBlank()) return null
        return try {
            format(evaluate(expression))
        } catch (e: RuntimeException) {
            null
        }
    }

    fun format(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        return BigDecimal(value)
            .round(DISPLAY_CONTEXT)
            .stripTrailingZeros()
            .toPlainString()
    }

    private class Parser(private val text: String) {
        private var position = 0

        fun atEnd(): Boolean = position >= text.length

        fun current(): Char = if (atEnd()) ' ' else text[position]

        fun skipSpaces() {
            while (!atEnd() && text[position] == ' ') position++
        }

        fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                skipSpaces()
                when {
                    accept('+') -> value += parseTerm()
                    accept('-') -> value -= parseTerm()
                    else -> return value
                }
            }
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (true) {
                skipSpaces()
                when {
                    accept('*') -> value *= parseFactor()
                    accept('/') -> {
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        value /= divisor
                    }
                    // Implicit multiplication: 2π, 2(3+1), 3sin(45).
                    startsFactor() -> value *= parseFactor()
                    else -> return value
                }
            }
        }

        /** True when the next character can begin a factor without an explicit operator. */
        private fun startsFactor(): Boolean {
            if (atEnd()) return false
            val c = text[position]
            return c == '(' || c == 'π' || c == '√' || c.isLetter()
        }

        private fun parseFactor(): Double {
            skipSpaces()
            if (accept('-')) return -parseFactor()
            if (accept('+')) return parseFactor()
            if (accept('√')) {
                val value = parseFactor()
                if (value < 0) throw ArithmeticException("Square root of a negative number")
                return Math.sqrt(value)
            }
            if (accept('(')) {
                val value = parseExpression()
                skipSpaces()
                if (!accept(')')) throw IllegalArgumentException("Missing ')'")
                return value
            }
            var value = parsePower()
            while (accept('%')) value /= 100.0
            return value
        }

        /** Number or constant, then any number of exponents: 2^3^2 parses as 2^(3^2). */
        private fun parsePower(): Double {
            var value = parseAtom()
            skipSpaces()
            if (accept('^')) value = Math.pow(value, parsePower())
            return value
        }

        private fun parseAtom(): Double {
            skipSpaces()
            if (accept('π')) return Math.PI
            if (!atEnd() && text[position].isLetter()) return parseFunction()
            return parseNumber()
        }

        /** sin/cos/tan (degrees), log (base 10) and ln, applied to the following factor. */
        private fun parseFunction(): Double {
            val start = position
            while (!atEnd() && text[position].isLetter()) position++
            val name = text.substring(start, position)
            if (name !in FUNCTIONS) throw IllegalArgumentException("Unknown function '$name'")
            val argument = parseFactor()
            return when (name) {
                "sin" -> Math.sin(Math.toRadians(argument))
                "cos" -> Math.cos(Math.toRadians(argument))
                "tan" -> Math.tan(Math.toRadians(argument))
                "log" -> Math.log10(argument)
                else -> Math.log(argument)
            }
        }

        private fun parseNumber(): Double {
            skipSpaces()
            val start = position
            var seenDot = false
            while (!atEnd()) {
                val c = text[position]
                if (c.isDigit()) {
                    position++
                } else if (c == '.' && !seenDot) {
                    seenDot = true
                    position++
                } else {
                    break
                }
            }
            if (start == position) throw IllegalArgumentException("Number expected")
            return text.substring(start, position).toDouble()
        }

        private fun accept(c: Char): Boolean {
            if (!atEnd() && text[position] == c) {
                position++
                return true
            }
            return false
        }
    }
}
