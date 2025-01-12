package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.exception.ItemNotFoundException
import dev.meloda.shelt.model.entity.TokenEntity
import dev.meloda.shelt.model.validation.TokenValidationModel
import dev.meloda.shelt.service.TokenService
import dev.meloda.shelt.service.UserService
import dev.meloda.shelt.validator.TokenValidator
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.*

class TokenController(
    private val service: TokenService,
    private val userService: UserService,
    private val validator: TokenValidator
) : Controller() {

    override var validation: RouteValidation? = {
        validate<CreateToken> { body ->
            validator.validate(
                TokenValidationModel(
                    id = body.id,
                    token = body.token
                )
            )
        }

        validate<List<CreateToken>> { bodies ->
            validator.validateAll(
                bodies.map { body ->
                    TokenValidationModel(
                        id = body.id,
                        token = body.token
                    )
                }
            )
        }

        validate<UpdateToken> { body ->
            validator.validate(
                TokenValidationModel(
                    id = null,
                    token = body.token
                )
            )
        }
    }

    override fun Route.routes() {
        authenticate {
            route("/tokens") {
                installValidation()

                get {
                    val tokens = service.getAll().map(TokenEntity::asPresentation)
                    respondSuccess { tokens }
                }
                post {
                    val body = call.receive<CreateToken>()
                    val id = service.insert(
                        TokenEntity(
                            id = body.id?.toUUID() ?: UUID.randomUUID(),
                            token = body.token
                        )
                    ).toString()
                    respondSuccess(HttpStatusCode.Created) { id }
                }
                post("batch") {
                    val entities = call.receive<List<CreateToken>>().map { body ->
                        TokenEntity(
                            id = body.id?.toUUID() ?: UUID.randomUUID(),
                            token = body.token
                        )
                    }
                    val ids = service.insertAll(entities).map(UUID::toString)
                    respondSuccess(HttpStatusCode.Created) { ids }
                }
                delete("{id}") {
                    val id = call.parameters["id"]!!.toUUID()
                    service.getById(id) ?: throw ItemNotFoundException("token with id $id not found")

                    val isSuccess = service.delete(id)
                    respondSuccess { isSuccess }
                }
                patch("{id}") {
                    val id = call.parameters["id"]!!.toUUID()
                    val current = service.getById(id) ?: throw ItemNotFoundException("token with id $id not found")
                    val body = call.receive<UpdateToken>()
                    val new = TokenEntity(
                        id = id,
                        token = body.token ?: current.token
                    )

                    val isSuccess = service.update(id, new)
                    respondSuccess { isSuccess }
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
    val id: String? = null,
    val token: String
)

@Serializable
private data class UpdateToken(
    val token: String? = null
)

@Serializable
private data class TamedInfo(
    val isTamed: Boolean,
    val telegramUserId: Long?
)