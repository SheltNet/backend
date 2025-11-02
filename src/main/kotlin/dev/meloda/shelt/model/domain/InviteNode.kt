package dev.meloda.shelt.model.domain

import dev.meloda.shelt.model.dto.InviteNodeDto
import kotlinx.datetime.Instant
import java.util.*

data class InviteNode(
    val id: UUID,
    val inviteId: UUID,
    val nodeId: UUID,
    val createdAt: Instant,
) {
    fun mapToDto(): InviteNodeDto = InviteNodeDto(
        id = id.toString(),
        inviteId = inviteId.toString(),
        nodeId = nodeId.toString(),
        createdAt = createdAt.toString()
    )
}
