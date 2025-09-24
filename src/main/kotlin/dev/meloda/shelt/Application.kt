package dev.meloda.shelt

import dev.meloda.shelt.common.TaskManager
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.config.Environment.initEnvironment
import dev.meloda.shelt.plugin.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import org.jetbrains.exposed.sql.Database
import org.koin.ktor.ext.inject
import kotlin.properties.Delegates

var applicationDb: Database by Delegates.notNull()
var isReady: Boolean = false

fun main() {
    embeddedServer(
        factory = Netty,
        configure = {
            connectors.add(
                EngineConnectorBuilder().apply {
                    host = Environment.HOST
                    port = Environment.PORT
                }
            )
        },
        module = Application::module
    ).start(wait = true)
}

fun Application.module() {
    initEnvironment()
    configureDatabase()
    configureAutoHeadResponse()
    configureCORS()
    configureStatusPages()
    configureCallLogging()
    configureRateLimit()
    configureSockets()
    configureDI()
    configureContentNegotiation()
    configureAuthentication()
    configureRouting()

    initTaskManager()

    isReady = true
}

private fun Application.initTaskManager() {
    val taskManager: TaskManager by inject()
    taskManager.init()
}
