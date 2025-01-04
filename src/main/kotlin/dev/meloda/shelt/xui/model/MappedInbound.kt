package dev.meloda.shelt.xui.model

data class MappedInbound(
    val clientStats: List<XUIClientStat>,
    val down: Int,
    val enable: Boolean,
    val expiryTime: Int,
    val id: Int,
    val listen: String,
    val port: Int,
    val protocol: String,
    val remark: String,
    val settings: XUIInboundSettings,
    val sniffing: String,
    val streamSettings: XUIInboundStreamSettings?,
    val tag: String,
    val total: Int,
    val up: Int
)