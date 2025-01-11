package dev.meloda.shelt.xui.model

import kotlinx.serialization.Serializable

@Serializable
data class XUIInboundSettings(
    val clients: List<XUIClient>,
    val decryption: String,
//    val fallbacks: List<Any?>
)

