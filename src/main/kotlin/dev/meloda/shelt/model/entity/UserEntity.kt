package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.User
import java.util.*

data class UserEntity(
    val id: UUID,
    val telegramId: Long,
    val token: String,
    val state: Int,
    val paymentDay: Int,
    val notifyDays: String?,
    val showQrCode: Boolean,
    val price: Int?,
    val additionalPaymentInfo: String?,
) {

    fun asPresentation(): User = User(
        id = id.toString(),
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
