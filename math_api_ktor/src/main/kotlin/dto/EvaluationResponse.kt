package com.example.dto

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable

data class EvaluationResponse(val success: Boolean,val expression: String,
                              @Serializable(with = BigDecimalSerializer::class)
                              val result: BigDecimal) {
}