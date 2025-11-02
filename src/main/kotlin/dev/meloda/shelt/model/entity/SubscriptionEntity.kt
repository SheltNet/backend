package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.domain.Subscription
import kotlinx.datetime.Instant
import java.util.*

data class SubscriptionEntity(
    val id: UUID,
    val userId: UUID,
    val nodeId: UUID,
    val createdAt: Instant,
) {
    fun mapToDomain(): Subscription = Subscription(
        id = id,
        userId = userId,
        nodeId = nodeId,
        createdAt = createdAt
    )
}
