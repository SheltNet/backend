package dev.meloda.shelt.plugin

import dev.hayden.KHealth
import dev.meloda.shelt.isReady
import io.ktor.server.application.*

fun Application.configureHealth() {

    install(KHealth) {
        readyChecks {
            check("ready") { isReady }
        }
        healthChecks {
            check("healthy") { true }
        }
    }
}