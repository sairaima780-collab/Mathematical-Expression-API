package com.example.engine

import kotlin.math.abs
import kotlin.math.pow

class ShuntingYard {

    fun evaluate(tokens: List<Token>): Double {

        val output = mutableListOf<Token>()
        val operators = mutableListOf<Token>()

        var expectOperand = true

        for (token in tokens) {

            when (token) {

                is NumberToken -> {
                    output.add(token)
                    expectOperand = false
                }

                LeftParen -> {
                    operators.add(token)
                    expectOperand = true
                }

                RightParen -> {

                    if (expectOperand) {
                        throw IllegalArgumentException(
                            "Unexpected ')'"
                        )
                    }

                    while (
                        operators.isNotEmpty() &&
                        operators.last() != LeftParen
                    ) {
                        output.add(operators.removeLast())
                    }

                    if (operators.isEmpty()) {
                        throw IllegalArgumentException(
                            "Mismatched parentheses"
                        )
                    }

                    operators.removeLast()

                    expectOperand = false
                }

                is OperatorToken -> {

                    var operator = token.operator

                    // Handle unary minus
                    if (
                        operator == Operator.MINUS &&
                        expectOperand
                    ) {
                        output.add(NumberToken(0.0))
                    }

                    // A binary operator cannot appear when
                    // another operator is already expected.
                    if (
                        expectOperand &&
                        operator != Operator.MINUS
                    ) {
                        throw IllegalArgumentException(
                            "Unexpected operator"
                        )
                    }

                    val currentOperator = OperatorToken(operator)

                    while (
                        operators.isNotEmpty() &&
                        operators.last() is OperatorToken
                    ) {

                        val topOperator =
                            operators.last() as OperatorToken

                        val shouldPop =
                            if (isRightAssociative(operator)) {
                                precedence(topOperator) >
                                        precedence(currentOperator)
                            } else {
                                precedence(topOperator) >=
                                        precedence(currentOperator)
                            }

                        if (!shouldPop) {
                            break
                        }

                        output.add(operators.removeLast())
                    }

                    operators.add(currentOperator)

                    expectOperand = true
                }
            }
        }

        if (tokens.isEmpty()) {
            throw IllegalArgumentException(
                "Expression is empty"
            )
        }

        if (expectOperand) {
            throw IllegalArgumentException(
                "Expression cannot end with an operator"
            )
        }

        // Remove remaining operators
        while (operators.isNotEmpty()) {

            val operator = operators.removeLast()

            if (operator == LeftParen) {
                throw IllegalArgumentException(
                    "Mismatched parentheses"
                )
            }

            output.add(operator)
        }

        return evaluatePostfix(output)
    }


    private fun precedence(
        token: OperatorToken
    ): Int {

        return when (token.operator) {

            Operator.PLUS,
            Operator.MINUS -> 1

            Operator.MULTIPLY,
            Operator.DIVIDE,
            Operator.MODULO -> 2

            Operator.POWER -> 3
        }
    }


    private fun isRightAssociative(
        operator: Operator
    ): Boolean {

        return operator == Operator.POWER
    }


    private fun evaluatePostfix(
        tokens: List<Token>
    ): Double {

        val stack = mutableListOf<Double>()

        for (token in tokens) {

            when (token) {

                is NumberToken -> {
                    stack.add(token.value)
                }

                is OperatorToken -> {

                    if (stack.size < 2) {
                        throw IllegalArgumentException(
                            "Invalid expression"
                        )
                    }

                    val right = stack.removeLast()
                    val left = stack.removeLast()

                    val result = when (token.operator) {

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

                    stack.add(result)
                }

                else -> {
                    throw IllegalArgumentException(
                        "Unexpected token in postfix expression"
                    )
                }
            }
        }

        if (stack.size != 1) {
            throw IllegalArgumentException(
                "Invalid expression"
            )
        }

        return cleanFloatingPoint(stack.last())
    }


    private fun cleanFloatingPoint(
        value: Double
    ): Double {

        val rounded = kotlin.math.round(value * 1_000_000_000.0) /
                1_000_000_000.0

        return if (abs(rounded) < 1e-10) {
            0.0
        } else {
            rounded
        }
    }
}