package dev.meloda.shelt.model

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.entity.SubscriptionEntity
import kotlinx.serialization.Serializable

@Serializable
data class Subscription(
    val id: String,
    val userId: String,
    val subscription: String
) {

    fun asEntity(): SubscriptionEntity = SubscriptionEntity(
        id = id.toUUID(),
        userId = userId.toUUID(),
        subscription = subscription
    )
}