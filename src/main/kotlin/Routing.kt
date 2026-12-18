package com.example

import Evaluator
import Parser
import Tokenizer
import io.ktor.http.*
import io.ktor.server.application.Application
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {

        get("/health") {
            call.respond(
                HealthResponse("ok")
            )
        }

        get("/evaluate") {
            val expression = call.request.queryParameters["expression"]

            if (expression == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf(
                        "error" to "INVALID_EXPRESSION",
                        "message" to "Expression is required"
                    )
                )
                return@get
            }

            try {
                val tokens = Tokenizer(expression).tokenize()
                val ast = Parser(tokens).parse()
                val result = Evaluator().evaluate(ast)

                call.respond(
                    EvaluateResponse(
                        expression = expression,
                        result = result
                    )
                )

            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse(
                        error = "INVALID_EXPRESSION",
                        message = e.message ?: "Invalid expression"
                    )
                )
            }
        }
    }
}