package com.example

import kotlinx.serialization.Serializable

@Serializable
data class EvaluateResponse(
    val expression: String,
    val result: Double
)

@Serializable
data class ErrorResponse(
    val error: String,
    val message: String
)

@Serializable
data class HealthResponse(
    val status: String
)