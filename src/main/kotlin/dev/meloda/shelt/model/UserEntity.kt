package dev.meloda.shelt.model

import dev.meloda.shelt.common.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.*

@Serializable
data class UserEntity(
    @Serializable(with = UUIDSerializer::class) val id: UUID,
    val telegramId: Long,
    val token: String,
    val state: Int
)
