package dev.meloda.shelt.xui.model

import kotlinx.serialization.Serializable

@Serializable
data class MappedInbound(
    val clientStats: List<XUIClientStat>,
    val down: Long,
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
    val total: Long,
    val up: Long
)