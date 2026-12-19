package com.example.engine

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.round

class Evaluator {

    fun evaluate(expr: Expr): Double {

        val result = when (expr) {

            is NumberExpr -> {
                expr.value
            }

            is UnaryExpr -> {
                when (expr.operator) {

                    Operator.MINUS ->
                        -evaluate(expr.operand)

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
                        left + right

                    Operator.MINUS ->
                        left - right

                    Operator.MULTIPLY ->
                        left * right

                    Operator.DIVIDE -> {

                        if (right == 0.0) {
                            throw ArithmeticException(
                                "Division by zero"
                            )
                        }

                        left / right
                    }

                    Operator.MODULO -> {

                        if (right == 0.0) {
                            throw ArithmeticException(
                                "Division by zero"
                            )
                        }

                        left % right
                    }

                    Operator.POWER ->
                        left.pow(right)
                }
            }
        }

        return cleanResult(result)
    }

    private fun cleanResult(value: Double): Double {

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
    }
}