package dev.meloda.shelt.model

import java.util.*

data class SubscriptionEntity(
    val id: UUID,
    val userId: UUID,
    val subscription: String
)
