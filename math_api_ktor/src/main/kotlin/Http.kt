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
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Patch)
        allowHeader(HttpHeaders.Authorization)
        allowHeader("MyCustomHeader")
        anyHost() // @TODO: Don't do this in production if possible. Try to limit it.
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
