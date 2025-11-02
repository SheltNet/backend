package dev.meloda.shelt.plugin

import dev.meloda.shelt.common.EventManager
import dev.meloda.shelt.logger
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import org.koin.ktor.ext.inject

fun Routing.configureWebSockets() {
    val eventManager: EventManager by inject()

    route("ws") {
        webSocket {
            eventManager.init(this)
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
                logger.error("WebSocket exception: ${exception.localizedMessage}")
                logger.error(exception.stackTraceToString())
            }.also { eventManager.stop() }
        }
    }
}
