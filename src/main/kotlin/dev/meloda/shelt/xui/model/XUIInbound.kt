package dev.meloda.shelt.xui.model

data class XUIInbound(
    val clientStats: List<XUIClientStat>,
    val down: Int,
    val enable: Boolean,
    val expiryTime: Int,
    val id: Int,
    val listen: String,
    val port: Int,
    val protocol: String,
    val remark: String,
    val settings: String,
    val sniffing: String,
    val streamSettings: String?,
    val tag: String,
    val total: Int,
    val up: Int
)
