package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.domain.Invite
import kotlinx.datetime.Instant
import java.util.*

data class InviteEntity(
    val id: UUID,
    val tokenSha256: String,
    val usedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant?,
    val expiredAt: Instant,
    val attempts: Int,
    val totalTraffic: Long?,
    val configDurationDays: Int?,
    val title: String?,
) {
    fun mapToDomain(): Invite = Invite(
        id = id,
        tokenSha256 = tokenSha256,
        usedAt = usedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        expiredAt = expiredAt,
        attempts = attempts,
        totalTraffic = totalTraffic,
        configDurationDays = configDurationDays,
        title = title
    )
}
