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
        route("/servers") {
            get {
                val servers = service.getAll()
                respondSuccess { servers }
            }
            post {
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
            delete("{id}") {
                val id = call.parameters["id"]!!.let(UUID::fromString)
                if (service.delete(id)) {
                    respondSuccess { 1 }
                }
            }
            patch("{id}") {
                val id = call.parameters["id"]!!.let(UUID::fromString)
                val current = service.getById(id)!!
                val body = call.receive<UpdateServer>()
                val new = current.copy(
                    locationIndex = body.locationIndex ?: current.locationIndex,
                    url = body.url ?: current.url,
                    name = body.name ?: current.name,
                    port = body.port ?: current.port,
                    subsPath = body.subsPath ?: current.subsPath,
                    subsPort = body.subsPort ?: current.subsPort
                )

                if (service.update(id, new)) {
                    respondSuccess { new }
                }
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