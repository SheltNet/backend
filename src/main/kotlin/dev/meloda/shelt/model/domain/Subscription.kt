package dev.meloda.shelt.model.domain

import dev.meloda.shelt.model.dto.SubscriptionDto
import kotlinx.datetime.Instant
import java.util.*

data class Subscription(
    val id: UUID,
    val userId: UUID,
    val nodeId: UUID,
    val createdAt: Instant,
) {
    fun mapToDto(): SubscriptionDto = SubscriptionDto(
        id = userId.toString(),
        userId = userId.toString(),
        nodeId = nodeId.toString(),
        createdAt = createdAt.toString()
    )
}
