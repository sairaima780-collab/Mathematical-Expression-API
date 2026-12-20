
package com.example.engine

class Tokenizer(private val input: String) {

    companion object {
        private const val MAX_EXPRESSION_LENGTH = 250
        private const val MAX_NUMBER_DIGITS = 15
        private const val MAX_DECIMAL_PLACES = 10
        private const val MAX_OPERATORS = 40
    }

    fun tokenize(): List<Token> {

        // Validation 1: Expression length
        require(input.length <= MAX_EXPRESSION_LENGTH) {
            "Expression exceeds maximum length"
        }

        // Validation 2: Empty expression
        require(input.isNotBlank()) {
            "Expression cannot be empty"
        }

        val tokens = mutableListOf<Token>()
        var i = 0
        var operatorCount = 0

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

                    val numberText = input.substring(start, i)

                    // Validation 3: Only one decimal point
                    require(numberText.count { it == '.' } <= 1) {
                        "Invalid number format"
                    }

                    // Validation 4: Reject "." and "5."
                    require(
                        numberText != "." &&
                                !numberText.endsWith(".")
                    ) {
                        "Invalid number format"
                    }

                    // Validation 5: Maximum 15 digits
                    val totalDigits = numberText.count { it.isDigit() }

                    require(totalDigits <= MAX_NUMBER_DIGITS) {
                        "Number exceeds maximum digit limit"
                    }

                    // Validation 6: Maximum 10 decimal places
                    val decimalPlaces =
                        if (numberText.contains(".")) {
                            numberText.substringAfter(".").length
                        } else {
                            0
                        }

                    require(decimalPlaces <= MAX_DECIMAL_PLACES) {
                        "Number exceeds maximum decimal places"
                    }

                    val number = numberText.toBigDecimalOrNull()
                        ?: throw IllegalArgumentException("Invalid number")

                    tokens.add(NumberToken(number))
                }

                input[i] == '+' -> {
                    tokens.add(OperatorToken(Operator.PLUS))
                    operatorCount++
                    i++
                }

                input[i] == '-' -> {
                    tokens.add(OperatorToken(Operator.MINUS))
                    operatorCount++
                    i++
                }

                input[i] == '*' -> {
                    if (i + 1 < input.length && input[i + 1] == '*') {
                        tokens.add(OperatorToken(Operator.POWER))
                        operatorCount++
                        i += 2
                    } else {
                        tokens.add(OperatorToken(Operator.MULTIPLY))
                        operatorCount++
                        i++
                    }
                }

                input[i] == '/' -> {
                    tokens.add(OperatorToken(Operator.DIVIDE))
                    operatorCount++
                    i++
                }

                input[i] == '%' -> {
                    tokens.add(OperatorToken(Operator.MODULO))
                    operatorCount++
                    i++
                }

                input[i] == '^' -> {
                    tokens.add(OperatorToken(Operator.POWER))
                    operatorCount++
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

            // Validation 7: Maximum operator tokens
            require(operatorCount <= MAX_OPERATORS) {
                "Expression exceeds maximum operator count"
            }
        }

        return tokens
    }
}
