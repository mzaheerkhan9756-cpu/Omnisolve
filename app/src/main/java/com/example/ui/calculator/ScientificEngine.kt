package com.example.ui.calculator

import kotlin.math.PI
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object ScientificEngine {
    fun evaluate(rawExpression: String, isDegreeMode: Boolean): Result<Double> {
        val cleaned = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", "pi")
            .replace("√(", "sqrt(")
            .replace("√", "sqrt")
            .replace("²", "^2")
            .replace("\\s+".toRegex(), "")
            .trim()

        if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Empty expression"))

        return try {
            val balanced = autoCloseParens(cleaned)
            val parser = Parser(balanced, isDegreeMode)
            val value = parser.parse()
            if (value.isNaN() || value.isInfinite()) {
                Result.failure(ArithmeticException("Math error"))
            } else {
                // Clean floating-point noise like sin(180°) = 1.22e-16
                val sanitized = if (abs(value) < 1e-12) 0.0 else value
                Result.success(sanitized)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun formatResult(value: Double): String {
        if (value == 0.0) return "0"
        val absVal = abs(value)
        if (absVal >= 1e12 || (absVal > 0 && absVal < 1e-7)) {
            return String.format(java.util.Locale.US, "%.6e", value)
                .replace(Regex("0+e"), "e")
                .replace(Regex("\\.e"), "e")
        }
        val rounded = java.math.BigDecimal.valueOf(value)
            .setScale(10, java.math.RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
        return if (rounded == "-0") "0" else rounded
    }

    private fun autoCloseParens(expr: String): String {
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        return if (open > close) expr + ")".repeat(open - close) else expr
    }

    private class Parser(private val src: String, private val isDegree: Boolean) {
        private var pos = 0

        fun parse(): Double {
            val result = parseAddSub()
            if (pos < src.length) {
                throw IllegalArgumentException("Unexpected character '${src[pos]}'")
            }
            return result
        }

        private fun peek(): Char? = if (pos < src.length) src[pos] else null

        private fun parseAddSub(): Double {
            var left = parseMulDiv()
            while (pos < src.length) {
                when (src[pos]) {
                    '+' -> { pos++; left += parseMulDiv() }
                    '-' -> { pos++; left -= parseMulDiv() }
                    else -> break
                }
            }
            return left
        }

        private fun parseMulDiv(): Double {
            var left = parseUnary()
            while (pos < src.length) {
                when (src[pos]) {
                    '*' -> { pos++; left *= parseUnary() }
                    '/' -> {
                        pos++
                        val right = parseUnary()
                        if (right == 0.0) throw ArithmeticException("Division by zero")
                        left /= right
                    }
                    // Implicit multiplication: 2(3), 2pi, 2sin(30), (2)(3)
                    '(', 'p', 'e', 's', 'c', 't', 'l' -> {
                        left *= parseUnary()
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            return when (peek()) {
                '+' -> { pos++; parseUnary() }
                '-' -> { pos++; -parseUnary() }
                else -> parsePower()
            }
        }

        private fun parsePower(): Double {
            val base = parsePrimary()
            return if (peek() == '^') {
                pos++
                val exp = parseUnary()
                base.pow(exp)
            } else {
                base
            }
        }

        private fun parsePrimary(): Double {
            val ch = peek() ?: throw IllegalArgumentException("Unexpected end")

            if (ch == '(') {
                pos++
                val inner = parseAddSub()
                if (peek() != ')') throw IllegalArgumentException("Missing ')'")
                pos++
                return inner
            }

            if (ch.isDigit() || ch == '.') {
                val start = pos
                var hasDot = false
                while (pos < src.length && (src[pos].isDigit() || (!hasDot && src[pos] == '.'))) {
                    if (src[pos] == '.') hasDot = true
                    pos++
                }
                return src.substring(start, pos).toDouble()
            }

            if (ch.isLetter()) {
                val start = pos
                while (pos < src.length && src[pos].isLetter()) pos++
                val name = src.substring(start, pos).lowercase()
                return when (name) {
                    "pi" -> PI
                    "e" -> E
                    "sin" -> {
                        val arg = parseFunctionArg()
                        sin(if (isDegree) Math.toRadians(arg) else arg)
                    }
                    "cos" -> {
                        val arg = parseFunctionArg()
                        cos(if (isDegree) Math.toRadians(arg) else arg)
                    }
                    "tan" -> {
                        val arg = parseFunctionArg()
                        val rad = if (isDegree) Math.toRadians(arg) else arg
                        if (abs(cos(rad)) < 1e-12) throw ArithmeticException("Undefined")
                        tan(rad)
                    }
                    "log" -> {
                        val arg = parseFunctionArg()
                        if (arg <= 0.0) throw ArithmeticException("Invalid log input")
                        log10(arg)
                    }
                    "ln" -> {
                        val arg = parseFunctionArg()
                        if (arg <= 0.0) throw ArithmeticException("Invalid ln input")
                        ln(arg)
                    }
                    "sqrt" -> {
                        val arg = parseFunctionArg()
                        if (arg < 0.0) throw ArithmeticException("Negative root")
                        sqrt(arg)
                    }
                    else -> throw IllegalArgumentException("Unknown function '$name'")
                }
            }

            throw IllegalArgumentException("Invalid token '$ch'")
        }

        private fun parseFunctionArg(): Double {
            return if (peek() == '(') {
                pos++
                val value = parseAddSub()
                if (peek() != ')') throw IllegalArgumentException("Missing ')'")
                pos++
                value
            } else {
                parsePrimary()
            }
        }
    }
}
