package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.UUIDSerializer
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.ServerEntity
import dev.meloda.shelt.service.ServerService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.*

class ServerController(private val service: ServerService) : Controller() {

    override fun Route.routes() {
        authenticate {
            route("/servers") {
                get {
                    val servers = service.getAll()
                    respondSuccess { servers }
                }
                post {
                    val body = call.receive<CreateServer>()

                    val id = service.insert(
                        ServerEntity(
                            id = body.id ?: UUID.randomUUID(),
                            locationIndex = body.locationIndex,
                            url = body.url,
                            name = body.name,
                            path = body.path,
                            port = body.port,
                            subsPath = body.subsPath,
                            subsPort = body.subsPort,
                            cookie = body.cookie
                        )
                    )
                    respondSuccess(HttpStatusCode.Created) { id }
                }
                post("batch") {
                    val servers = call.receive<List<CreateServer>>()

                    val ids = service.insertAll(
                        servers.map { body ->
                            ServerEntity(
                                id = body.id ?: UUID.randomUUID(),
                                locationIndex = body.locationIndex,
                                url = body.url,
                                name = body.name,
                                port = body.port,
                                path = body.path,
                                subsPath = body.subsPath,
                                subsPort = body.subsPort,
                                cookie = body.cookie
                            )
                        }
                    )
                    respondSuccess(HttpStatusCode.Created) { ids }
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
                        path = body.path ?: current.path,
                        subsPath = body.subsPath ?: current.subsPath,
                        subsPort = body.subsPort ?: current.subsPort,
                        cookie = body.cookie?.takeIf { it.isNotEmpty() } ?: current.cookie
                    )

                    if (service.update(id, new)) {
                        respondSuccess { new }
                    }
                }
            }
        }
    }
}

@Serializable
private data class CreateServer(
    @Serializable(with = UUIDSerializer::class) val id: UUID?,
    val locationIndex: Int,
    val url: String,
    val name: String,
    val port: Int,
    val path: String,
    val subsPath: String,
    val subsPort: Int,
    val cookie: String?
)

@Serializable
private data class UpdateServer(
    val locationIndex: Int?,
    val url: String?,
    val name: String?,
    val port: Int?,
    val path: String?,
    val subsPath: String?,
    val subsPort: Int?,
    val cookie: String?
)
