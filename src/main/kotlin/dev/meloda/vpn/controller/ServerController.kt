package dev.meloda.vpn.controller

import dev.meloda.vpn.base.Controller
import dev.meloda.vpn.common.respondSuccess
import dev.meloda.vpn.model.ServerEntity
import dev.meloda.vpn.service.ServerService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import java.util.*

class ServerController(private val service: ServerService) : Controller() {

    override fun Route.routes() {
        get("/servers") {
            val users = service.getAll()
            respondSuccess { users }
        }
        post("/servers") {
            val server = call.receive<CreateServer>()

            val id = service.insert(
                ServerEntity(
                    id = UUID.randomUUID(),
                    locationIndex = server.locationIndex,
                    url = server.url,
                    name = server.name,
                    port = server.port,
                    subsPath = server.subsPath,
                    subsPort = server.subsPort
                )
            )
            respondSuccess(HttpStatusCode.Created) { id }
        }
    }
}

private data class CreateServer(
    val locationIndex: Int,
    val url: String,
    val name: String,
    val port: Int,
    val subsPath: String,
    val subsPort: Int
)