
package com.example.api

import com.example.dto.EvaluationRequest
import com.example.dto.EvaluationResponse
import com.example.service.EvaluationService
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.plugins.bodylimit.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

private const val MAX_EXPRESSION_LENGTH = 250
fun Route.evaluationRoutes() {

    val evaluationService = EvaluationService()
    route("/evaluate") {

        install(RequestBodyLimit) {
            bodyLimit {
                4 * 1024L // 4 KB
            }

            // POST /evaluate
            post {
                val contentType = call.request.headers[HttpHeaders.ContentType]

                if (
                    contentType
                        ?.substringBefore(";")
                        ?.trim()
                        ?.equals("application/json", ignoreCase = true) != true
                ) {
                    call.respond(
                        HttpStatusCode.UnsupportedMediaType,
                        "Content-Type must be application/json"
                    )
                    return@post
                }
                val request = call.receive<EvaluationRequest>()

                // HTTP validation: reject empty or whitespace-only expressions
                if (request.expression.isBlank()) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        "Expression cannot be empty or blank"
                    )
                    return@post
                }
                if (request.expression.length > MAX_EXPRESSION_LENGTH) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        "Expression exceeds maximum length of 250 characters"
                    )
                    return@post
                }

                val result = evaluationService.evaluate(request.expression)

                val response = EvaluationResponse(
                    success = true,
                    expression = request.expression,
                    result = result
                )

                call.respond(response)
            }

            // GET /evaluate?expression=10+5*2
            get {

                val expressions = call.request.queryParameters.getAll("expression")

                if (expressions == null || expressions.size != 1) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        "Exactly one expression parameter is required"
                    )
                    return@get
                }

                val expression = expressions.single()

                // HTTP validation: reject missing or blank query parameters
                if (expression.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        "Expression query parameter is required"
                    )
                    return@get
                }
                if (expression.length > MAX_EXPRESSION_LENGTH) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        "Expression exceeds maximum length of 250 characters"
                    )
                    return@get
                }
                val result = evaluationService.evaluate(expression)

                val response = EvaluationResponse(
                    success = true,
                    expression = expression,
                    result = result
                )

                call.respond(response)
            }
        }
    }
}


