package dev.meloda.shelt.model.domain

import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.dto.user.UserDto
import kotlinx.datetime.Instant
import java.util.*

data class User(
    val id: UUID,
    val telegramId: Long,
    val title: String?,
    val status: UserStatus,
    val createdAt: Instant,
    val registeredAt: Instant?,
    val updatedAt: Instant?,
    val expiredAt: Instant?,
    val totalTraffic: Long?,
    val download: Long,
    val upload: Long,
    val paying: Boolean,
    val notifyDays: String?,
    val showQrCode: Boolean,
    val hwIds: String?
) {
    fun mapToDto(): UserDto = UserDto(
        id = id.toString(),
        telegramId = telegramId,
        title = title,
        status = status.name,
        createdAt = createdAt.toString(),
        registeredAt = registeredAt?.toString(),
        updatedAt = updatedAt?.toString(),
        expiredAt = expiredAt?.toString(),
        totalTraffic = totalTraffic,
        download = download,
        upload = upload,
        paying = paying,
        notifyDays = notifyDays,
        showQrCode = showQrCode,
        hwIds = hwIds
    )
}
