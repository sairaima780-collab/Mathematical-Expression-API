package com.example.engine

import java.math.BigDecimal

class Evaluator {
    companion object {
        private const val MAX_POWER_EXPONENT = 100
        private const val MAX_POWER_RESULT_PRECISION = 1000
    }

    fun evaluate(expr: Expr): BigDecimal {

        val result = when (expr) {

            is NumberExpr -> {
                expr.value
            }

            is UnaryExpr -> {
                when (expr.operator) {

                    Operator.MINUS ->
                        evaluate(expr.operand).negate()

                    else ->
                        throw IllegalArgumentException(
                            "Invalid unary operator"
                        )
                }
            }

            is BinaryExpr -> {

                val left = evaluate(expr.left)
                val right = evaluate(expr.right)

                when (expr.operator) {

                    Operator.PLUS ->
                        left.add(right)

                    Operator.MINUS ->
                        left.subtract(right)

                    Operator.MULTIPLY ->
                        left.multiply(right)

                    Operator.DIVIDE -> {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Division by zero")
                        }

                        left.divide(right, 9, java.math.RoundingMode.HALF_UP)
                    }

                    Operator.MODULO -> {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Modulo by zero")
                        }

                        left.remainder(right)
                    }

                    Operator.POWER ->
                        calculatePower(left, right)
                }
            }
        }

        return cleanResult(result)
    }

    /*private fun cleanResult(value: Double): Double {

        if (!value.isFinite()) {
            throw ArithmeticException(
                "Result is not a finite number"
            )
        }

        val rounded =
            round(value * 1_000_000_000.0) /
                    1_000_000_000.0

        return if (abs(rounded) < 1e-10) {
            0.0
        } else {
            rounded
        }

    }*/
    private fun cleanResult(value: BigDecimal): BigDecimal {
        return value
            .setScale(9, java.math.RoundingMode.HALF_UP)
            .stripTrailingZeros()
    }

    private fun calculatePower(
        base: BigDecimal,
        exponent: BigDecimal
    ): BigDecimal {

        // Validation 1: Exponent must be within our supported range
        if (
            exponent.abs().compareTo(
                BigDecimal.valueOf(MAX_POWER_EXPONENT.toLong())
            ) > 0
        ) {
            throw ArithmeticException(
                "Exponent exceeds maximum supported limit"
            )
        }

        // Validation 2: Exponent must be an integer
        val exponentValue = try {
            exponent.intValueExact()
        } catch (e: ArithmeticException) {
            throw ArithmeticException(
                "Fractional exponents are not supported"
            )
        }

        // Validation 3: Zero cannot have a negative exponent
        if (
            base.compareTo(BigDecimal.ZERO) == 0 &&
            exponentValue < 0
        ) {
            throw ArithmeticException(
                "Zero cannot have a negative exponent"
            )
        }

        // Validation 4: Prevent excessively large results
        val estimatedPrecision =
            base.precision().toLong() *
                    kotlin.math.abs(exponentValue.toLong())

        if (estimatedPrecision > MAX_POWER_RESULT_PRECISION) {
            throw ArithmeticException(
                "Power result exceeds maximum supported size"
            )
        }

        // Calculate positive exponent first
        val positiveResult = base.pow(
            kotlin.math.abs(exponentValue)
        )

        // Handle negative exponents
        return if (exponentValue < 0) {

            BigDecimal.ONE.divide(
                positiveResult,
                9,
                java.math.RoundingMode.HALF_UP
            )

        } else {
            positiveResult
        }
    }

}