package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.ServerEntity
import dev.meloda.shelt.service.ServerService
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
        delete("/servers/{id}") {
            val id = call.parameters["id"]!!.let(UUID::fromString)
            if (service.delete(id)) {
                respondSuccess { 1 }
            }
        }
        patch("/servers/{id}") {
            val id = call.parameters["id"]!!.let(UUID::fromString)
            val current = service.getById(id)!!
            val server = call.receive<UpdateServer>()
            val new = current.copy(
                locationIndex = server.locationIndex ?: current.locationIndex,
                url = server.url ?: current.url,
                name = server.name ?: current.name,
                port = server.port ?: current.port,
                subsPath = server.subsPath ?: current.subsPath,
                subsPort = server.subsPort ?: current.subsPort
            )

            if (service.update(id, new)) {
                respondSuccess { 1 }
            }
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

private data class UpdateServer(
    val locationIndex: Int?,
    val url: String?,
    val name: String?,
    val port: Int?,
    val subsPath: String?,
    val subsPort: Int?
)