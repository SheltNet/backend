package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.domain.User
import kotlinx.datetime.Instant
import java.util.*

data class UserEntity(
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
    fun mapToDomain(): User = User(
        id = id,
        telegramId = telegramId,
        title = title,
        status = status,
        createdAt = createdAt,
        registeredAt = registeredAt,
        updatedAt = updatedAt,
        expiredAt = expiredAt,
        totalTraffic = totalTraffic,
        download = download,
        upload = upload,
        paying = paying,
        notifyDays = notifyDays,
        showQrCode = showQrCode,
        hwIds = hwIds
    )
}
