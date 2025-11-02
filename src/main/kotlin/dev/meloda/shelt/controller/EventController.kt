package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.EventManager
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.dto.event.EventDto
import io.ktor.server.request.*
import io.ktor.server.routing.*

class EventController(
    private val eventManager: EventManager,
) : Controller {
    override val basePath: String = "/events"

    override fun Route.applyRoutes() {
        post {
            val body = call.receive<EventDto>()
            eventManager.handle(body)
            respondSuccess { 1 }
        }
    }
}
