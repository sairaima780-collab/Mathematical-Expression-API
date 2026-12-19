package com.example.engine

sealed interface Token

data class NumberToken(
    val value: Double
) : Token

data class OperatorToken(
    val operator: Operator
) : Token

data object LeftParen : Token
data object RightParen : Token