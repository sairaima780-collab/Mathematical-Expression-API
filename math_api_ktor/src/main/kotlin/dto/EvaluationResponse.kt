package com.example.dto

import kotlinx.serialization.Serializable

@Serializable
data class EvaluationResponse(val success: Boolean,val expression: String,val result: Double) {
}