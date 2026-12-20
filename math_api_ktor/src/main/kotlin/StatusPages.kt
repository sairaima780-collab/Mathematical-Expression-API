
package com.example

import com.example.dto.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.plugins.callid.callId
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.plugins.*

fun Application.configureStatusPages() {
    install(StatusPages) {

        // 1. Invalid mathematical expression
        exception<IllegalArgumentException> { call, cause ->
            val requestId = call.callId ?: "unknown"

            call.respond(
                status = HttpStatusCode.BadRequest,
                message = ErrorResponse(
                    message = cause.message ?: "Invalid expression",
                    requestId = requestId
                )
            )
        }

        // 2. Invalid mathematical operation
        exception<ArithmeticException> { call, cause ->
            val requestId = call.callId ?: "unknown"

            call.respond(
                status = HttpStatusCode.BadRequest,
                message = ErrorResponse(
                    message = cause.message ?: "Invalid mathematical operation",
                    requestId = requestId
                )
            )
        }
        // Request body exceeds the configured limit
        exception<PayloadTooLargeException> { call, _ ->
            val requestId = call.callId ?: "unknown"

            call.respond(
                status = HttpStatusCode.PayloadTooLarge,
                message = ErrorResponse(
                    message = "Request body exceeds the maximum allowed size",
                    requestId = requestId
                )
            )
        }

// Unsupported request content type
        exception<UnsupportedMediaTypeException> { call, _ ->
            val requestId = call.callId ?: "unknown"

            call.respond(
                status = HttpStatusCode.UnsupportedMediaType,
                message = ErrorResponse(
                    message = "Unsupported content type",
                    requestId = requestId
                )
            )
        }

// Request body cannot be converted into the expected format
        exception<ContentTransformationException> { call, _ ->
            val requestId = call.callId ?: "unknown"

            call.respond(
                status = HttpStatusCode.BadRequest,
                message = ErrorResponse(
                    message = "Invalid request body",
                    requestId = requestId
                )
            )
        }

// Ktor request validation errors
        exception<BadRequestException> { call, cause ->
            val requestId = call.callId ?: "unknown"

            call.respond(
                status = HttpStatusCode.BadRequest,
                message = ErrorResponse(
                    message = cause.message ?: "Invalid request",
                    requestId = requestId
                )
            )
        }
        // 3. Unexpected server error
        exception<Throwable> { call, cause ->
            val requestId = call.callId ?: "unknown"

            call.application.log.error(
                "Unhandled exception. Request ID: $requestId",
                cause
            )

            call.respond(
                status = HttpStatusCode.InternalServerError,
                message = ErrorResponse(
                    message = "Internal Server Error",
                    requestId = requestId
                )
            )
        }

// 404 - Endpoint not found
        status(HttpStatusCode.NotFound) { call, status ->
            call.respond(
                status = status,
                message = ErrorResponse(
                    message = "Endpoint not found",
                    requestId = call.callId ?: "unknown"
                )
            )
        }

// 405 - HTTP method not allowed
        status(HttpStatusCode.MethodNotAllowed) { call, status ->
            call.respond(
                status = status,
                message = ErrorResponse(
                    message = "HTTP method not allowed for this endpoint",
                    requestId = call.callId ?: "unknown"
                )
            )
        }

// 429 - Rate limit exceeded
        status(HttpStatusCode.TooManyRequests) { call, status ->
            call.respond(
                status = status,
                message = ErrorResponse(
                    message = "Too many requests. Please try again later.",
                    requestId = call.callId ?: "unknown"
                )
            )
        }
        // 403 - Forbidden (CORS or other forbidden requests)
        status(HttpStatusCode.Forbidden) { call, status ->
            call.respond(
                status = status,
                message = ErrorResponse(
                    message = "Request is not allowed from this origin",
                    requestId = call.callId ?: "unknown"
                )
            )
        }

    }
}
