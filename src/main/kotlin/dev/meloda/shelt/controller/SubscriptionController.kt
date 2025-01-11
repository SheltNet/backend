package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.UUIDSerializer
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.SubscriptionEntity
import dev.meloda.shelt.service.SubscriptionService
import dev.meloda.shelt.service.UserService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.*

class SubscriptionController(
    private val service: SubscriptionService,
    private val userService: UserService
) : Controller() {

    override fun Route.routes() {
        authenticate {
            route("/subscriptions") {
                get {
                    val subscriptions = service.getAll()
                    respondSuccess { subscriptions }
                }
                post {
                    val body = call.receive<CreateSubscription>()
                    val user = userService.getByToken(body.userToken) ?: throw NullPointerException("F off")

                    val id = service.insert(
                        SubscriptionEntity(
                            id = body.id ?: UUID.randomUUID(),
                            userId = user.id,
                            subscription = body.subscription
                        )
                    )
                    respondSuccess(HttpStatusCode.Created) { id }
                }
                post("batch") {
                    val subscriptions = call.receive<List<CreateSubscription>>()
                    val entities = subscriptions.map { body ->
                        SubscriptionEntity(
                            id = body.id ?: UUID.randomUUID(),
                            userId = userService.getByToken(body.userToken)?.id
                                ?: throw NullPointerException("F off"),
                            subscription = body.subscription

                        )
                    }
                    val ids = service.insertAll(entities)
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
                    val body = call.receive<UpdateSubscription>()
                    val user = body.userToken?.let { token ->
                        userService.getByToken(body.userToken)
                    } ?: userService.getById(current.userId)!!

                    val new = current.copy(
                        userId = user.id,
                        subscription = body.subscription ?: current.subscription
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
private data class CreateSubscription(
    @Serializable(with = UUIDSerializer::class) val id: UUID?,
    val userToken: String,
    val subscription: String
)

@Serializable
private data class UpdateSubscription(
    val userToken: String?,
    val subscription: String?
)
