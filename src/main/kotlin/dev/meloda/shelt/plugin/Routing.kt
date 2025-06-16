package dev.meloda.shelt.plugin

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.EventManager
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.controller.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import org.koin.core.annotation.KoinInternalApi
import org.koin.ktor.ext.getKoin
import org.koin.ktor.ext.inject


fun Application.configureRouting() {
    val eventManager: EventManager by inject()

    val controllersClasses = listOf(
        XUIController::class,
        ServerController::class,
        UserController::class,
        SubscriptionController::class,
        TokenController::class,
        DatabaseController::class
    )
    val controllers: List<Controller> = controllersClasses.map {
        @OptIn(KoinInternalApi::class)
        getKoin().scopeRegistry.rootScope.get(it)
    }

    routing {
        controllers.forEach { it.createRoutes(this) }

        rateLimit {
            get("/") {
                val requestsLeft = call.response.headers["X-RateLimit-Remaining"]
                call.respondText("Welcome to the home page! $requestsLeft requests left.")
            }
        }

        route("ws") {
            webSocket {
                eventManager.init(this@configureRouting, this)
                eventManager.start()

                runCatching {
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            outgoing.send(Frame.Text("YOU SAID: $text"))
                            if (text.equals("bye", ignoreCase = true)) {
                                close(CloseReason(CloseReason.Codes.NORMAL, "Client said BYE"))
                            }

                            if (text.equals("error", ignoreCase = true)) {
                                close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "F off, ERROR"))
                            }
                        }
                    }
                }.onFailure { exception ->
                    println("WebSocket exception: ${exception.localizedMessage}")
                }.also { eventManager.stop() }
            }

            authenticate {
                post {
                    val body = call.receive<String>()
                    eventManager.emit(body)
                    respondSuccess { 1 }
                }
            }
        }
    }
}




