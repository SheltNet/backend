package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.UUIDSerializer
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.TokenEntity
import dev.meloda.shelt.service.TokenService
import dev.meloda.shelt.service.UserService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.*

class TokenController(
    private val service: TokenService,
    private val userService: UserService
) : Controller() {

    override fun Route.routes() {
        authenticate {
            route("/tokens") {
                get {
                    val tokens = service.getAll()
                    respondSuccess { tokens }
                }
                post {
                    val body = call.receive<CreateToken>()
                    val id = service.insert(
                        TokenEntity(
                            id = body.id ?: UUID.randomUUID(),
                            token = body.token
                        )
                    )
                    respondSuccess(HttpStatusCode.Created) { id }
                }
                post("batch") {
                    val entities = call.receive<List<CreateToken>>().map { body ->
                        TokenEntity(
                            id = body.id ?: UUID.randomUUID(),
                            token = body.token
                        )
                    }
                    val ids = service.insertAll(entities)
                    respondSuccess(HttpStatusCode.Created) { ids }
                }
                delete("{id}") {
                    val id = call.parameters["id"]!!.let(UUID::fromString)
                    if (service.delete(id = id)) {
                        respondSuccess { 1 }
                    }
                }
                patch("{id}") {
                    val id = call.parameters["id"]!!.let(UUID::fromString)
                    val current = service.getById(id)!!
                    val body = call.receive<UpdateToken>()
                    val new = TokenEntity(
                        id = id,
                        token = body.token ?: current.token
                    )
                    if (service.update(id = id, entity = new)) {
                        respondSuccess { new }
                    }
                }
                route("{token}") {
                    get("exists") {
                        val token = call.parameters["token"]!!
                        val exists = service.exists(token)
                        respondSuccess { exists }
                    }
                    get("tamed") {
                        val token = call.parameters["token"]!!
                        val userWithToken = userService.getByToken(token)

                        respondSuccess {
                            TamedInfo(
                                isTamed = userWithToken != null,
                                telegramUserId = userWithToken?.telegramId
                            )
                        }
                    }
                }
            }
        }
    }
}

@Serializable
private data class CreateToken(
    @Serializable(with = UUIDSerializer::class) val id: UUID?,
    val token: String
)

@Serializable
private data class UpdateToken(
    val token: String?
)

@Serializable
private data class TamedInfo(
    val isTamed: Boolean,
    val telegramUserId: Long?
)