package dev.meloda.shelt.model

import dev.meloda.shelt.common.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.*

@Serializable
data class TokenEntity(
    @Serializable(with = UUIDSerializer::class) val id: UUID,
    val token: String
)