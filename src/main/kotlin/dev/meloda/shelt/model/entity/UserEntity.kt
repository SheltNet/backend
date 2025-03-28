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
) {

    fun asPresentation(): User = User(
        id = id.toString(),
        telegramId = telegramId,
        token = token,
        state = state,
        paymentDay = paymentDay,
        notifyDays = notifyDays,
        showQrCode = showQrCode
    )
}
