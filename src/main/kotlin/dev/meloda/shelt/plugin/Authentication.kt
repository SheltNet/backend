package dev.meloda.shelt.plugin

import dev.meloda.shelt.common.apiKey
import io.ktor.server.application.*
import io.ktor.server.auth.*

fun Application.configureAuthentication() {
    install(Authentication) {
        apiKey()
    }
}
