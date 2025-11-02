package dev.meloda.shelt.model.entity

import java.util.*

data class InsertSubscriptionEntity(
    val userId: UUID,
    val nodeId: UUID,
)
