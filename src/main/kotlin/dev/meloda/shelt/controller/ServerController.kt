package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.exception.ItemNotFoundException
import dev.meloda.shelt.model.entity.ServerEntity
import dev.meloda.shelt.model.validation.ServerValidationModel
import dev.meloda.shelt.service.ServerService
import dev.meloda.shelt.validator.ServerValidator
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.*

class ServerController(
    private val service: ServerService,
    private val validator: ServerValidator
) : Controller() {

    override var validation: RouteValidation? = {
        validate<CreateServer> { body ->
            validator.validate(
                ServerValidationModel(
                    id = body.id,
                    locationIndex = body.locationIndex,
                    url = body.url,
                    name = body.name,
                    port = body.port,
                    path = body.path,
                    subsPath = body.subsPath,
                    subsPort = body.subsPort,
                    cookie = body.cookie
                )
            )
        }

        validate<List<CreateServer>> { bodies ->
            validator.validateAll(
                bodies.map { body ->
                    ServerValidationModel(
                        id = body.id,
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
        }

        validate<UpdateServer> { body ->
            validator.validate(
                ServerValidationModel(
                    id = null,
                    locationIndex = body.locationIndex,
                    url = body.url,
                    name = body.name,
                    port = body.port,
                    path = body.path,
                    subsPath = body.subsPath,
                    subsPort = body.subsPort,
                    cookie = body.cookie
                )
            )
        }
    }

    override fun Route.routes() {
        authenticate {
            route("/servers") {
                installValidation()

                get {
                    val servers = service.getAll().map(ServerEntity::asPresentation)
                    respondSuccess { servers }
                }
                post {
                    val body = call.receive<CreateServer>()

                    val id = service.insert(
                        ServerEntity(
                            id = body.id?.toUUID() ?: UUID.randomUUID(),
                            locationIndex = body.locationIndex,
                            url = body.url,
                            name = body.name,
                            path = body.path,
                            port = body.port,
                            subsPath = body.subsPath,
                            subsPort = body.subsPort,
                            cookie = body.cookie,
                            ip = body.ip
                        )
                    ).toString()
                    respondSuccess(HttpStatusCode.Created) { id }
                }
                post("batch") {
                    val servers = call.receive<List<CreateServer>>()

                    val ids = service.insertAll(
                        servers.map { body ->
                            ServerEntity(
                                id = body.id?.toUUID() ?: UUID.randomUUID(),
                                locationIndex = body.locationIndex,
                                url = body.url,
                                name = body.name,
                                port = body.port,
                                path = body.path,
                                subsPath = body.subsPath,
                                subsPort = body.subsPort,
                                cookie = body.cookie,
                                ip = body.ip
                            )
                        }
                    ).map(UUID::toString)
                    respondSuccess(HttpStatusCode.Created) { ids }
                }
                delete("{id}") {
                    val id = call.parameters["id"]!!.toUUID()
                    service.getById(id) ?: throw ItemNotFoundException("Server with id $id not found")

                    val isSuccess = service.delete(id)
                    respondSuccess { isSuccess }
                }
                patch("{id}") {
                    val id = call.parameters["id"]!!.toUUID()
                    val current = service.getById(id) ?: throw ItemNotFoundException("Server with id $id not found")
                    val body = call.receive<UpdateServer>()
                    val new = current.copy(
                        locationIndex = body.locationIndex ?: current.locationIndex,
                        url = body.url ?: current.url,
                        name = body.name ?: current.name,
                        port = body.port ?: current.port,
                        path = body.path ?: current.path,
                        subsPath = body.subsPath ?: current.subsPath,
                        subsPort = body.subsPort ?: current.subsPort,
                        cookie = body.cookie?.takeIf { it.isNotEmpty() } ?: current.cookie,
                        ip = body.ip ?: current.ip
                    )

                    val isSuccess = service.update(id, new)
                    respondSuccess { isSuccess }
                }
            }
        }
    }
}

@Serializable
private data class CreateServer(
    val id: String? = null,
    val locationIndex: Int,
    val url: String,
    val name: String,
    val port: Int,
    val path: String,
    val subsPath: String,
    val subsPort: Int,
    val cookie: String? = null,
    val ip: String
)

@Serializable
private data class UpdateServer(
    val locationIndex: Int? = null,
    val url: String? = null,
    val name: String? = null,
    val port: Int? = null,
    val path: String? = null,
    val subsPath: String? = null,
    val subsPort: Int? = null,
    val cookie: String? = null,
    val ip: String? = null
)
