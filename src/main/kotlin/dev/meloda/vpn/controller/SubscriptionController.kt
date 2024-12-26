package dev.meloda.vpn.controller

import dev.meloda.vpn.base.Controller
import dev.meloda.vpn.common.respondSuccess
import dev.meloda.vpn.model.SubscriptionEntity
import dev.meloda.vpn.service.SubscriptionService
import dev.meloda.vpn.service.UserService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import java.util.*

class SubscriptionController(
    private val service: SubscriptionService,
    private val userService: UserService
) : Controller() {

    override fun Route.routes() {
        get("/subscriptions") {
            val subscriptions = service.getAll()
            respondSuccess { subscriptions }
        }

        post("/subscriptions") {
            val subscription = call.receive<CreateSubscription>()
            val user = userService.getBySecret(subscription.userSecret) ?: throw NullPointerException("F off")

            val id = service.insert(
                SubscriptionEntity(
                    id = UUID.randomUUID(),
                    userId = user.id,
                    subscription = subscription.subscription
                )
            )
            respondSuccess(HttpStatusCode.Created) { id }
        }
    }
}

private data class CreateSubscription(
    val userSecret: String,
    val subscription: String
)