package com.example

import io.ktor.server.application.*
import io.ktor.http.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.response.*
import io.ktor.server.plugins.openapi.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.swagger.*
import io.ktor.server.plugins.callid.*
import java.util.UUID
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.request.*
import org.slf4j.event.Level
import io.ktor.server.plugins.defaultheaders.*

fun Application.configureHttp() {
    //With request IDs, we can identify an individual request across:
    //- HTTP processing.
    //- Service execution.
    //- Mathematical engine execution.
    //- Logging.
    //- Error handling.
    //This is called request correlation.
    //How will request ID reach the logs?
    //We will use something called MDC (Mapped Diagnostic Context).
    install(CallId) {
        generate {
            UUID.randomUUID().toString() //Universally Unique Identifier.
        }

        replyToHeader("X-Request-ID")
    }
    //when a request arrives:
    //1. CallId generates a UUID.
    //2. CallLogging obtains that ID.
    //3. callIdMdc("requestId") places it in MDC for the request's logging context.
    //4. Logback reads %X{requestId}.
    //5. Your log output displays the request ID.
    install(CallLogging) {
        callIdMdc("requestId")

        level = Level.INFO

        format { call ->
            val status = call.response.status()?.value ?: "unknown"
            val duration = call.processingTimeMillis()

            "${call.request.httpMethod.value} " +
                    "${call.request.path()} - " +
                    "Status: $status - " +
                    "Duration: ${duration}ms"
        }
    }
    install(CORS) {
        // Allow only our local frontend
        allowHost("localhost:5500", schemes = listOf("http"))
        allowHost("127.0.0.1:5500", schemes = listOf("http"))
        allowHost(
            "frontend-sandy-six-27dp58uic0.vercel.app",
            schemes = listOf("https")
        )
        // Our API supports GET and POST
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Options)

        // Allow JSON requests
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Accept)

        // Let frontend JavaScript read these response headers
        exposeHeader("X-Request-ID")
        exposeHeader("X-RateLimit-Limit")
        exposeHeader("X-RateLimit-Remaining")
        exposeHeader("X-RateLimit-Reset")
        exposeHeader("Retry-After")

        maxAgeInSeconds = 3600
    }
    install(DefaultHeaders) {
        header("X-Content-Type-Options", "nosniff")
        header("X-Frame-Options", "DENY")
        header("Referrer-Policy", "no-referrer")
    }

    routing {
        openAPI(path = "openapi") {
            /*
             Documentation source configuration goes here.
    
             This can be from file (documentation.yaml), or it can be served dynamically from your sources using the
             `describe {}` API on routes.  When `openApi` enabled in Gradle, these calls will be automatically injected
             based on your code and comments.
             */
        }
    }
    routing {
        swaggerUI(path = "openapi") {
            /*
             Documentation source configuration goes here.
    
             This can be from file (documentation.yaml), or it can be served dynamically from your sources using the
             `describe {}` API on routes.  When `openApi` enabled in Gradle, these calls will be automatically injected
             based on your code and comments.
             */
        }
    }
}
