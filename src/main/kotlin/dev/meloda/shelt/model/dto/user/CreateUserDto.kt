package dev.meloda.shelt.model.dto.user

import dev.meloda.shelt.model.entity.InsertUserEntity
import kotlinx.serialization.Serializable

@Serializable
data class CreateUserDto(
    val id: String? = null,
    val telegramId: Long,
    val title: String? = null,
    val paying: Boolean? = null,
    val notifyDays: String? = null,
    val showQrCode: Boolean? = true,
    val expiredAt: String? = null,
    val totalTraffic: Long? = null,
) {
    fun mapToEntity(): InsertUserEntity = InsertUserEntity(
        telegramId = telegramId,
        title = title,
        paying = paying,
        notifyDays = notifyDays,
        expiredAt = expiredAt,
        totalTraffic = totalTraffic,
    )
}
