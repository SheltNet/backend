package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.asLong
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.exception.ItemNotFoundException
import dev.meloda.shelt.model.UserState
import dev.meloda.shelt.model.entity.UserEntity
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
    private val validator: UserValidator,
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
                    val users = service.getAll().map(UserEntity::asPresentation)
                    respondSuccess { users }
                }
                get("tgid/{tgid}") {
                    val telegramId = call.parameters["tgid"]!!.asLong()
                    val user = service.getByTelegramId(telegramId)?.asPresentation()
                    respondSuccess { user }
                }
                post {
                    val body = call.receive<CreateUser>()
                    val id = service.insert(
                        UserEntity(
                            id = body.id?.toUUID() ?: UUID.randomUUID(),
                            telegramId = body.telegramUserId,
                            token = body.token,
                            state = body.state?.let(UserState::parse)?.value ?: UserState.TOKEN.value,
                            paymentDay = body.paymentDay ?: 15,
                            notifyDays = body.notifyDays,
                            showQrCode = body.showQrCode == true,
                            price = body.price,
                            additionalPaymentInfo = body.additionalPaymentInfo
                        )
                    ).toString()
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
                                state = body.state?.let(UserState::parse)?.value ?: UserState.TOKEN.value,
                                paymentDay = body.paymentDay ?: 15,
                                notifyDays = body.notifyDays,
                                showQrCode = body.showQrCode == true,
                                price = body.price,
                                additionalPaymentInfo = body.additionalPaymentInfo
                            )
                        }
                    ).map(UUID::toString)
                    respondSuccess(HttpStatusCode.Created) { ids }
                }
                route("{id}") {
                    get {
                        val id = call.parameters["id"]!!.toUUID()
                        val current = service.getById(id)
                        respondSuccess { current }
                    }
                    delete {
                        val id = call.parameters["id"]!!.toUUID()
                        service.getById(id) ?: throw ItemNotFoundException("User with id $id not found")

                        val isSuccess = service.delete(id)
                        respondSuccess { isSuccess }
                    }
                    patch {
                        val id = call.parameters["id"]!!.toUUID()
                        val current = service.getById(id) ?: throw ItemNotFoundException("User with id $id not found")

                        val body = call.receive<UpdateUser>()

                        // TODO: 15-Feb-25, Danil Nikolaev: improve nullable fields
                        val new = current.copy(
                            token = body.token ?: current.token,
                            state = body.state ?: current.state,
                            paymentDay = body.paymentDay ?: current.paymentDay,
                            notifyDays = body.notifyDays ?: current.notifyDays,
                            showQrCode = body.showQrCode ?: current.showQrCode,
                            price = body.price ?: current.price,
                            additionalPaymentInfo = body.additionalPaymentInfo ?: current.additionalPaymentInfo
                        )

                        val isSuccess = service.update(id, new)
                        respondSuccess { isSuccess }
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
    val state: Int? = null,
    val paymentDay: Int? = null,
    val notifyDays: String? = null,
    val showQrCode: Boolean? = true,
    val price: Int? = null,
    val additionalPaymentInfo: String? = null,
)

@Serializable
private data class UpdateUser(
    val token: String? = null,
    val state: Int? = null,
    val paymentDay: Int? = null,
    val notifyDays: String? = null,
    val showQrCode: Boolean? = null,
    val price: Int? = null,
    val additionalPaymentInfo: String? = null,
)
