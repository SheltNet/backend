package dev.meloda.shelt.model.domain

import dev.meloda.shelt.model.dto.InviteDto
import kotlinx.datetime.Instant
import java.util.*

data class Invite(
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
    fun mapToDto(): InviteDto = InviteDto(
        id = id.toString(),
        tokenSha256 = tokenSha256,
        usedAt = usedAt?.toString(),
        createdAt = createdAt.toString(),
        updatedAt = updatedAt?.toString(),
        expiredAt = expiredAt.toString(),
        attempts = attempts,
        totalTraffic = totalTraffic,
        configDurationDays = configDurationDays,
        title = title
    )
}
