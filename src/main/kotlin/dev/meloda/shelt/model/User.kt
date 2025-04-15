package dev.meloda.shelt.model

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.entity.UserEntity
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val telegramId: Long,
    val token: String,
    val state: Int,
    val paymentDay: Int,
    val notifyDays: String?,
    val showQrCode: Boolean,
    val price: Int?,
    val additionalPaymentInfo: String?,
) {

    fun asEntity(): UserEntity = UserEntity(
        id = id.toUUID(),
        telegramId = telegramId,
        token = token,
        state = state,
        paymentDay = paymentDay,
        notifyDays = notifyDays,
        showQrCode = showQrCode,
        price = price,
        additionalPaymentInfo = additionalPaymentInfo,
    )
}
