package dev.meloda.vpn.plugin

import dev.hayden.KHealth
import io.ktor.server.application.*

fun Application.configureHealth() {
    install(KHealth)
}