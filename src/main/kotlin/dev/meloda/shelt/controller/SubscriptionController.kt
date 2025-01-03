package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.SubscriptionEntity
import dev.meloda.shelt.service.SubscriptionService
import dev.meloda.shelt.service.UserService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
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
                    val subscription = call.receive<CreateSubscription>()
                    val user = userService.getByToken(subscription.userToken) ?: throw NullPointerException("F off")

                    val id = service.insert(
                        SubscriptionEntity(
                            id = UUID.randomUUID(),
                            userId = user.id,
                            subscription = subscription.subscription
                        )
                    )
                    respondSuccess(HttpStatusCode.Created) { id }
                }
                post("batch") {
                    val subscriptions = call.receive<List<CreateSubscription>>()
                    val entities = subscriptions.map { subscription ->
                        SubscriptionEntity(
                            id = UUID.randomUUID(),
                            userId = userService.getByToken(subscription.userToken)?.id
                                ?: throw NullPointerException("F off"),
                            subscription = subscription.subscription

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
            }
        }
    }
}

private data class CreateSubscription(
    val userToken: String,
    val subscription: String
)
