
package com.example

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(
            Json {
                prettyPrint = true
                isLenient = false
                ignoreUnknownKeys = false
            }
        )
    }
}
//Configuration	Purpose
//prettyPrint = true	Makes JSON output readable
//isLenient = false	Keeps JSON parsing strict
//ignoreUnknownKeys = false	Rejects unexpected JSON properties