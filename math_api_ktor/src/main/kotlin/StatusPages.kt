
package com.example

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.callid.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*

fun Application.configureStatusPages() {

    install(StatusPages) {

        exception<Throwable> { call, cause ->

            val requestId = call.callId ?: "unknown"

            // Log the actual exception internally
            call.application.log.error(
                "Unhandled exception. Request ID: $requestId",
                cause
            )

            // Return a safe response to the client
            call.respondText(
                text = "Internal Server Error",
                status = HttpStatusCode.InternalServerError
            )
        }
    }
}
