package dev.meloda.shelt.model.dto

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.entity.InviteEntity
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class InviteDto(
    val id: String,
    val tokenSha256: String,
    val usedAt: String?,
    val createdAt: String,
    val updatedAt: String?,
    val expiredAt: String,
    val attempts: Int,
    val totalTraffic: Long?,
    val configDurationDays: Int?,
    val title: String?,
) {
    fun mapToEntity(): InviteEntity = InviteEntity(
        id = id.toUUID(),
        tokenSha256 = tokenSha256,
        usedAt = usedAt?.let(Instant::parse),
        createdAt = Instant.parse(createdAt),
        updatedAt = updatedAt?.let(Instant::parse),
        expiredAt = Instant.parse(expiredAt),
        attempts = attempts,
        totalTraffic = totalTraffic,
        configDurationDays = configDurationDays,
        title = title
    )
}
