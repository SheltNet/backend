package dev.meloda.shelt.xui.model

import kotlinx.serialization.Serializable

@Serializable
data class XUIClientStat(
    val down: Long,
    val email: String,
    val enable: Boolean,
    val expiryTime: Long,
    val id: Int,
    val inboundId: Int,
    val reset: Int,
    val total: Long,
    val up: Long
)