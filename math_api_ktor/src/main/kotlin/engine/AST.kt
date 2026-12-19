package com.example.engine

import java.math.BigDecimal

sealed interface Expr

data class NumberExpr(
    val value: BigDecimal
) : Expr

data class BinaryExpr(
    val left: Expr,
    val operator: Operator,
    val right: Expr
) : Expr

data class UnaryExpr(
    val operator: Operator,
    val operand: Expr
) : Expr

enum class Operator {
    PLUS,
    MINUS,
    MULTIPLY,
    DIVIDE,
    MODULO,
    POWER
}