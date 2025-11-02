package dev.meloda.shelt.model.entity

import kotlinx.datetime.Instant
import java.util.*

data class InsertInviteNodeEntity(
    val inviteId: UUID,
    val nodeId: UUID,
    val createdAt: Instant,
)
