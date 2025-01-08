package dev.meloda.shelt.model

import java.util.*

data class UserEntity(
    val id: UUID,
    val telegramId: Long,
    val token: String,
    val state: Int
)
