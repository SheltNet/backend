package dev.meloda.shelt.model.entity

import kotlinx.datetime.Instant
import java.util.*

data class InsertInviteEntity(
    val id: UUID? = null,
    val tokenSha256: String,
    val expiredAt: Instant,
    val totalTraffic: Long?,
    val configDurationDays: Int?,
    val title: String?,
)
