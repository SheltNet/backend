package dev.meloda

import dev.meloda.vpn.config.Environment
import dev.meloda.vpn.config.Environment.initEnvironment
import dev.meloda.vpn.plugin.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import org.jetbrains.exposed.sql.Database
import kotlin.properties.Delegates

fun main() {
    val server = embeddedServer(
        Netty,
        port = Environment.PORT,
        host = Environment.HOST,
        module = Application::module
    )
    server.start(wait = true)
}

var applicationDb: Database by Delegates.notNull()

fun Application.module() {
    initEnvironment()
    configureDatabase()
    configureStatusPages()
    configureHealth()
    configureCallLogging()
    configureRateLimit()
    configureSockets()
    configureDI()
    configureContentNegotiation()
    configureAuthentication()
    configureRouting()
}
