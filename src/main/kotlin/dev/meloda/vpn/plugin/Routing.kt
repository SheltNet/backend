package dev.meloda.vpn.plugin

import dev.meloda.vpn.base.Controller
import dev.meloda.vpn.controller.ServerController
import dev.meloda.vpn.controller.SubscriptionController
import dev.meloda.vpn.controller.UserController
import dev.meloda.vpn.controller.XUIController
import io.ktor.server.application.*
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import org.koin.core.annotation.KoinInternalApi
import org.koin.ktor.ext.getKoin

fun Application.configureRouting() {
    val controllersClasses = listOf(
        XUIController::class,
        ServerController::class,
        UserController::class,
        SubscriptionController::class
    )
    val controllers: List<Controller> = controllersClasses.map {
        @OptIn(KoinInternalApi::class)
        getKoin().scopeRegistry.rootScope.get(it)
    }

    routing {
        rateLimit {
            get("/") {
                val requestsLeft = call.response.headers["X-RateLimit-Remaining"]
                call.respondText("Welcome to the home page! $requestsLeft requests left.")
            }
        }

        webSocket("/") {
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    val text = frame.readText()
                    outgoing.send(Frame.Text("YOU SAID: $text"))
                    if (text.equals("bye", ignoreCase = true)) {
                        close(CloseReason(CloseReason.Codes.NORMAL, "Client said BYE"))
                    }
                }
            }
        }

        controllers.forEach { it.createRoutes(this) }
    }
}
