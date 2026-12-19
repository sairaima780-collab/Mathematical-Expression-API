package com.example.engine

sealed interface Expr

data class NumberExpr(
    val value: Double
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