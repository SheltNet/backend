package dev.meloda.vpn.plugin

import io.ktor.server.application.*
import io.ktor.server.plugins.ratelimit.*
import kotlin.time.Duration.Companion.seconds

fun Application.configureRateLimit() {
    install(RateLimit) {
        register {
            rateLimiter(limit = 5, refillPeriod = 5.seconds)
        }
    }
}
