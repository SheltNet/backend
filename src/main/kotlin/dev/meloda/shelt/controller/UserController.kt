package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.entity.UserEntity
import dev.meloda.shelt.model.UserState
import dev.meloda.shelt.model.validation.UserValidationModel
import dev.meloda.shelt.service.UserService
import dev.meloda.shelt.validator.UserValidator
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.*

class UserController(
    private val service: UserService,
    private val validator: UserValidator
) : Controller() {

    override var validation: RouteValidation? = {
        validate<CreateUser> { body ->
            validator.validate(
                UserValidationModel(
                    id = body.id,
                    token = body.token,
                    state = body.state
                )
            )
        }

        validate<List<CreateUser>> { bodies ->
            validator.validateAll(
                bodies.map { body ->
                    UserValidationModel(
                        id = body.id,
                        token = body.token,
                        state = body.state
                    )
                }
            )
        }

        validate<UpdateUser> { body ->
            validator.validate(
                UserValidationModel(
                    id = null,
                    token = body.token,
                    state = body.state
                )
            )
        }
    }

    override fun Route.routes() {
        authenticate {
            route("/users") {
                installValidation()

                get {
                    val users = service.getAll()
                    respondSuccess { users }
                }
                get("tgid/{tgid}") {
                    val telegramId = call.parameters["tgid"]?.toLongOrNull()!!
                    val user = service.getByTelegramId(telegramId)
                    respondSuccess { user }
                }
                post {
                    val body = call.receive<CreateUser>()
                    val id = service.insert(
                        UserEntity(
                            id = body.id?.toUUID() ?: UUID.randomUUID(),
                            telegramId = body.telegramUserId,
                            token = body.token,
                            state = UserState.parseOrNull(body.state ?: 0)?.value ?: UserState.TOKEN.value
                        )
                    )
                    respondSuccess(HttpStatusCode.Created) { id }
                }
                post("batch") {
                    val bodyList = call.receive<List<CreateUser>>()
                    val ids = service.insertAll(
                        bodyList.map { body ->
                            UserEntity(
                                id = body.id?.toUUID() ?: UUID.randomUUID(),
                                telegramId = body.telegramUserId,
                                token = body.token,
                                state = UserState.parseOrNull(body.state ?: 0)?.value ?: UserState.TOKEN.value
                            )
                        }
                    )
                    respondSuccess(HttpStatusCode.Created) { ids }
                }
                delete("{id}") {
                    val id = call.parameters["id"]!!.toUUID()
                    if (service.delete(id)) {
                        respondSuccess { 1 }
                    }
                }
                patch("{id}") {
                    val id = call.parameters["id"]!!.toUUID()
                    val current = service.getById(id)!!
                    val body = call.receive<UpdateUser>()

                    val new = current.copy(
                        token = body.token ?: current.token,
                        state = body.state ?: current.state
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
private data class CreateUser(
    val id: String? = null,
    val telegramUserId: Long,
    val token: String,
    val state: Int? = null
)

@Serializable
private data class UpdateUser(
    val token: String? = null,
    val state: Int? = null
)