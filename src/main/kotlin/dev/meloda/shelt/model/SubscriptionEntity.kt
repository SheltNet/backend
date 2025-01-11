package dev.meloda.shelt.model

import dev.meloda.shelt.common.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.*

@Serializable
data class SubscriptionEntity(
    @Serializable(with = UUIDSerializer::class )val id: UUID,
    @Serializable(with = UUIDSerializer::class )val userId: UUID,
    val subscription: String
)
