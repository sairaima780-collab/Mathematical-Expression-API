
package com.example

import io.ktor.server.application.*
import io.ktor.server.plugins.origin
import io.ktor.server.plugins.ratelimit.*
import kotlin.time.Duration.Companion.seconds
import io.ktor.server.request.*

fun Application.configureRateLimiting() {

    install(RateLimit) {

        global {
            rateLimiter(
                limit = 30,
                refillPeriod = 60.seconds
            )
            //requestKey as the identifier used to decide which rate-limit bucket a request belongs to.
            requestKey { call ->
                call.request.origin.remoteHost
            }
        }
    }
}
