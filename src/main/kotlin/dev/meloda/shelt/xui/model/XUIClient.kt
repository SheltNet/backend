package dev.meloda.shelt.xui.model

import kotlinx.serialization.Serializable

@Serializable
data class XUIClient(
    val email: String,
    val enable: Boolean,
    val expiryTime: Long,
    val flow: String,
    val id: String,
    val reset: Int,
    val subId: String,
    val tgId: String,
    val totalGB: Long
)