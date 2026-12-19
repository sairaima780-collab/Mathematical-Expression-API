
package com.example.api

import com.example.dto.HealthResponse
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.healthRoutes() {
    get("/health") {
        call.respond(
            HealthResponse(
                status = "UP",
                application = "Mathematical Expression API Application"
            )
        )
    }
}
