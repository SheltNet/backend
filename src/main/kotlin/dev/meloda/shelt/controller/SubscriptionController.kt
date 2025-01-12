package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.exception.ItemNotFoundException
import dev.meloda.shelt.model.entity.SubscriptionEntity
import dev.meloda.shelt.model.validation.SubscriptionValidationModel
import dev.meloda.shelt.service.SubscriptionService
import dev.meloda.shelt.service.UserService
import dev.meloda.shelt.validator.SubscriptionValidator
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.*

class SubscriptionController(
    private val service: SubscriptionService,
    private val validator: SubscriptionValidator,
    private val userService: UserService
) : Controller() {

    override var validation: RouteValidation? = {
        validate<CreateSubscription> { body ->
            validator.validate(
                SubscriptionValidationModel(
                    id = body.id,
                    userToken = body.userToken,
                    subscription = body.subscription
                )
            )
        }

        validate<List<CreateSubscription>> { bodies ->
            validator.validateAll(
                bodies.map { body ->
                    SubscriptionValidationModel(
                        id = body.id,
                        userToken = body.userToken,
                        subscription = body.subscription
                    )
                }
            )
        }

        validate<UpdateSubscription> { body ->
            validator.validate(
                SubscriptionValidationModel(
                    id = null,
                    userToken = body.userToken,
                    subscription = body.subscription
                )
            )
        }
    }

    override fun Route.routes() {
        authenticate {
            route("/subscriptions") {
                installValidation()

                get {
                    val subscriptions = service.getAll().map(SubscriptionEntity::asPresentation)
                    respondSuccess { subscriptions }
                }
                post {
                    val body = call.receive<CreateSubscription>()
                    val user = userService.getByToken(body.userToken) ?: throw NullPointerException("F off")

                    val id = service.insert(
                        SubscriptionEntity(
                            id = body.id?.toUUID() ?: UUID.randomUUID(),
                            userId = user.id,
                            subscription = body.subscription
                        )
                    ).toString()
                    respondSuccess(HttpStatusCode.Created) { id }
                }
                post("batch") {
                    val subscriptions = call.receive<List<CreateSubscription>>()
                    val entities = subscriptions.map { body ->
                        SubscriptionEntity(
                            id = body.id?.toUUID() ?: UUID.randomUUID(),
                            userId = userService.getByToken(body.userToken)?.id
                                ?: throw NullPointerException("F off"),
                            subscription = body.subscription

                        )
                    }
                    val ids = service.insertAll(entities).map(UUID::toString)
                    respondSuccess(HttpStatusCode.Created) { ids }
                }
                delete("{id}") {
                    val id = call.parameters["id"]!!.toUUID()
                    service.getById(id) ?: throw ItemNotFoundException("Subscription with id $id not found")

                    val isSuccess = service.delete(id)
                    respondSuccess { isSuccess }
                }
                patch("{id}") {
                    val id = call.parameters["id"]!!.toUUID()
                    val current =
                        service.getById(id) ?: throw ItemNotFoundException("Subscription with id $id not found")
                    val body = call.receive<UpdateSubscription>()

                    val user = body.userToken?.let {
                        userService.getByToken(body.userToken)
                    } ?: userService.getById(current.userId)!!

                    val new = current.copy(
                        userId = user.id,
                        subscription = body.subscription ?: current.subscription
                    )

                    val isSuccess = service.update(id, new)
                    respondSuccess { isSuccess }
                }
            }
        }
    }
}

@Serializable
private data class CreateSubscription(
    val id: String? = null,
    val userToken: String,
    val subscription: String
)

@Serializable
private data class UpdateSubscription(
    val userToken: String? = null,
    val subscription: String? = null
)
