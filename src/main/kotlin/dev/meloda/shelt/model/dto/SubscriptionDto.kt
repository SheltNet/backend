package dev.meloda.shelt.model.dto

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.entity.SubscriptionEntity
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionDto(
    val id: String,
    val userId: String,
    val nodeId: String,
    val createdAt: String,
) {
    fun mapToEntity(): SubscriptionEntity = SubscriptionEntity(
        id = id.toUUID(),
        userId = userId.toUUID(),
        nodeId = nodeId.toUUID(),
        createdAt = Instant.parse(createdAt)
    )
}
