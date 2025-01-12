package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.Subscription
import java.util.*

data class SubscriptionEntity(
    val id: UUID,
    val userId: UUID,
    val subscription: String
) {

    fun asPresentation(): Subscription = Subscription(
        id = id.toString(),
        userId = userId.toString(),
        subscription = subscription
    )
}
