package dev.meloda.vpn.model

import java.util.*

data class UserEntity(
    val id: UUID,
    val telegramUserName: String,
    val secret: String
)