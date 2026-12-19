package com.example.engine

import java.math.BigDecimal

sealed interface Token

data class NumberToken(
    val value: BigDecimal
) : Token

data class OperatorToken(
    val operator: Operator
) : Token

data object LeftParen : Token
data object RightParen : Token