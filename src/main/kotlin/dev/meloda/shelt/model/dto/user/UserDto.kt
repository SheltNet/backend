package dev.meloda.shelt.model.dto.user

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.entity.UserEntity
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val telegramId: Long,
    val title: String?,
    val status: String,
    val createdAt: String,
    val registeredAt: String?,
    val updatedAt: String?,
    val expiredAt: String?,
    val totalTraffic: Long?,
    val download: Long,
    val upload: Long,
    val paying: Boolean,
    val notifyDays: String?,
    val showQrCode: Boolean,
    val hwIds: String?
) {
    fun mapToEntity(): UserEntity = UserEntity(
        id = id.toUUID(),
        telegramId = telegramId,
        title = title,
        status = UserStatus.valueOf(status),
        createdAt = Instant.parse(createdAt),
        registeredAt = registeredAt?.let(Instant.Companion::parse),
        updatedAt = updatedAt?.let(Instant.Companion::parse),
        expiredAt = expiredAt?.let(Instant.Companion::parse),
        totalTraffic = totalTraffic,
        download = download,
        upload = upload,
        paying = paying,
        notifyDays = notifyDays,
        showQrCode = showQrCode,
        hwIds = hwIds
    )
}
