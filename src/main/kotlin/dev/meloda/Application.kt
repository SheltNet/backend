package dev.meloda

import dev.meloda.vpn.plugin.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main() {
    val server = embeddedServer(
        Netty,
        port = 8080,
        host = "0.0.0.0",
        module = Application::module
    )

    server.start(wait = true)
}

fun Application.module() {
    configureStatusPages()
    configureHealth()
    configureCallLogging()
    configureRateLimit()
    configureSockets()
    configureDI()
    configureContentNegotiation()
    configureDatabases()
    configureAuthentication()
    configureRouting()
}
