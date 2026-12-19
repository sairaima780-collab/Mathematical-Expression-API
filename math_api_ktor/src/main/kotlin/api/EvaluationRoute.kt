
package com.example.api

import com.example.dto.EvaluationRequest
import com.example.dto.EvaluationResponse
import com.example.service.EvaluationService
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.evaluationRoutes() {
    val evaluationService = EvaluationService()
    // POST /evaluate
    post("/evaluate") {

        val request = call.receive<EvaluationRequest>()
        val result = evaluationService.evaluate(request.expression)
        val response = EvaluationResponse(
            success = true,
            expression = request.expression,
            result = result
        )

        call.respond(response)
    }

    // GET /evaluate?expression=10+5*2
    get("/evaluate") {

        val expression = call.request.queryParameters["expression"]?: ""
        val result = evaluationService.evaluate(expression)
        // Temporary response until EvaluationService is connected
        val response = EvaluationResponse(
            success = true,
            expression = expression ?: "",
            result = result
        )

        call.respond(response)
    }
}
