package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.domain.InviteNode
import kotlinx.datetime.Instant
import java.util.*

data class InviteNodeEntity(
    val id: UUID,
    val inviteId: UUID,
    val nodeId: UUID,
    val createdAt: Instant,
) {
    fun mapToDomain(): InviteNode = InviteNode(
        id = id,
        inviteId = inviteId,
        nodeId = nodeId,
        createdAt = createdAt
    )
}
