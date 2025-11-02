package dev.meloda.shelt

import dev.meloda.shelt.common.*
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.config.Environment.initEnvironment
import dev.meloda.shelt.controller.*
import dev.meloda.shelt.plugin.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.util.logging.*
import org.koin.ktor.ext.get

val logger = KtorSimpleLogger("LOGGER")

fun main() {
    val server = embeddedServer(
        factory = Netty,
        configure = {
            connectors.add(
                EngineConnectorBuilder().apply {
                    host = Environment.host
                    port = Environment.port
                }
            )
        },
        module = Application::module
    )
    server.start(wait = true)
}

fun Application.module() {
    initEnvironment()
    configureDI()

    configureDatabase()
    configureAutoHeadResponse()
    configureConditionalHeaders()
    configureCachingHeaders()
    configureCORS()
    configureStatusPages()
    configureCallLogging()
    configureRateLimit()
    configureSockets()

    configureContentNegotiation()
    configureAuthentication()

    val controllers = listOf(
        get<UserController>(),
        get<InviteController>(),
        get<DatabaseController>(),
        get<NodeController>(),
        get<SubscriptionController>(),
        get<EventController>()
    )

    configureRouting(controllers = controllers)

    initUserPaymentNotifier()
    initNodeDeployManager()
    initNodeStatusManager()
    initStatsManager()
    initUserStatusManager()
}

private fun Application.initUserPaymentNotifier() {
    get<UserExpirationNotifier>().init()
}

private fun Application.initNodeDeployManager() {
    get<NodeDeployManager>().init()
}

private fun Application.initNodeStatusManager() {
    get<NodeStatusManager>().init()
}

private fun Application.initStatsManager() {
    get<StatsManager>().init()
}

private fun Application.initUserStatusManager() {
    get<UserStatusManager>().init()
}
