
package com.example.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.EncodeDefault

@Serializable
data class ErrorResponse(
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    val success: Boolean = false,
    val message: String,
    val requestId: String
)
