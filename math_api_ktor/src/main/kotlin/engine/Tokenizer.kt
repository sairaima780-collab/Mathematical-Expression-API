package com.example.engine

class Tokenizer(private val input: String) {

    fun tokenize(): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0

        while (i < input.length) {
            when {
                input[i].isWhitespace() -> {
                    i++
                }

                input[i].isDigit() || input[i] == '.' -> {
                    val start = i

                    while (
                        i < input.length &&
                        (input[i].isDigit() || input[i] == '.')
                    ) {
                        i++
                    }

                    val number = input.substring(start, i).toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid number")

                    tokens.add(NumberToken(number))
                }

                input[i] == '+' -> {
                    tokens.add(OperatorToken(Operator.PLUS))
                    i++
                }

                input[i] == '-' -> {
                    tokens.add(OperatorToken(Operator.MINUS))
                    i++
                }

                input[i] == '*' -> {
                    if (i + 1 < input.length && input[i + 1] == '*') {
                        tokens.add(OperatorToken(Operator.POWER))
                        i += 2
                    } else {
                        tokens.add(OperatorToken(Operator.MULTIPLY))
                        i++
                    }
                }

                input[i] == '/' -> {
                    tokens.add(OperatorToken(Operator.DIVIDE))
                    i++
                }

                input[i] == '%' -> {
                    tokens.add(OperatorToken(Operator.MODULO))
                    i++
                }

                input[i] == '^' -> {
                    tokens.add(OperatorToken(Operator.POWER))
                    i++
                }

                input[i] == '(' -> {
                    tokens.add(LeftParen)
                    i++
                }

                input[i] == ')' -> {
                    tokens.add(RightParen)
                    i++
                }

                else -> {
                    throw IllegalArgumentException(
                        "Unexpected character '${input[i]}' at $i"
                    )
                }
            }
        }

        return tokens
    }
}