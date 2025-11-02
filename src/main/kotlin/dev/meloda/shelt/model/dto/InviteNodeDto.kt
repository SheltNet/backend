package dev.meloda.shelt.model.dto

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.entity.InviteNodeEntity
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class InviteNodeDto(
    val id: String,
    val inviteId: String,
    val nodeId: String,
    val createdAt: String,
) {
    fun mapToEntity(): InviteNodeEntity = InviteNodeEntity(
        id = id.toUUID(),
        inviteId = inviteId.toUUID(),
        nodeId = nodeId.toUUID(),
        createdAt = Instant.parse(createdAt)
    )
}
