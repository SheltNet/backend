package dev.meloda.shelt.xui.model

import kotlinx.serialization.Serializable

@Serializable
data class XUIInbound(
    val clientStats: List<XUIClientStat>,
    val down: Long,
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
    val total: Long,
    val up: Long
)
