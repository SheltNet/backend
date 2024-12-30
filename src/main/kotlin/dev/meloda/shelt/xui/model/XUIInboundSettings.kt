package dev.meloda.shelt.xui.model

data class XUIInboundSettings(
    val clients: List<XUIClient>,
    val decryption: String,
    val fallbacks: List<Any?>
)

