package com.example.engine

class Parser(
    private val tokens: List<Token>
) {
    private var current = 0
    private var nestingDepth = 0

    fun parse(): Expr {
        if (tokens.isEmpty()) {
            throw IllegalArgumentException("Expression is empty")
        }

        val expression = parseExpression()

        if (current < tokens.size) {
            throw IllegalArgumentException(
                "Unexpected token at position $current"
            )
        }

        return expression
    }

    private fun parseExpression(): Expr {
        var left = parseTerm()

        while (current < tokens.size) {
            val token = tokens[current]

            if (token !is OperatorToken) {
                break
            }

            if (
                token.operator != Operator.PLUS &&
                token.operator != Operator.MINUS
            ) {
                break
            }

            current++

            val right = parseTerm()

            left = BinaryExpr(
                left = left,
                operator = token.operator,
                right = right
            )
        }

        return left
    }

    private fun parseTerm(): Expr {
        var left = parsePower()

        while (current < tokens.size) {
            val token = tokens[current]

            if (token !is OperatorToken) {
                break
            }

            if (
                token.operator != Operator.MULTIPLY &&
                token.operator != Operator.DIVIDE &&
                token.operator != Operator.MODULO
            ) {
                break
            }

            current++

            val right = parsePower()

            left = BinaryExpr(
                left = left,
                operator = token.operator,
                right = right
            )
        }

        return left
    }

    private fun parsePower(): Expr {
        val left = parseUnary()

        if (
            current < tokens.size &&
            tokens[current] is OperatorToken &&
            (tokens[current] as OperatorToken).operator == Operator.POWER
        ) {
            current++

            val right = parsePower()

            return BinaryExpr(
                left = left,
                operator = Operator.POWER,
                right = right
            )
        }

        return left
    }

    private fun parseUnary(): Expr {
        if (
            current < tokens.size &&
            tokens[current] is OperatorToken &&
            (tokens[current] as OperatorToken).operator == Operator.MINUS
        ) {
            current++

            return UnaryExpr(
                operator = Operator.MINUS,
                operand = parseUnary()
            )
        }

        return parsePrimary()
    }

    private fun parsePrimary(): Expr {

        if (current >= tokens.size) {
            throw IllegalArgumentException(
                "Expected number or '('"
            )
        }

        val token = tokens[current]

        return when (token) {

            is NumberToken -> {
                current++
                NumberExpr(token.value)
            }

            LeftParen -> {

                nestingDepth++

                if (nestingDepth > 50) {
                    throw IllegalArgumentException(
                        "Maximum nesting depth is 50"
                    )
                }

                current++

                val expression = parseExpression()

                if (
                    current >= tokens.size ||
                    tokens[current] != RightParen
                ) {
                    throw IllegalArgumentException(
                        "Expected ')'"
                    )
                }

                current++
                nestingDepth--

                expression
            }

            RightParen -> {
                throw IllegalArgumentException(
                    "Unexpected ')'"
                )
            }

            is OperatorToken -> {
                throw IllegalArgumentException(
                    "Unexpected operator"
                )
            }
        }
    }
}