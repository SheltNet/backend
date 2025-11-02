package dev.meloda.shelt.model

import kotlinx.serialization.Serializable

@Serializable
data class UserUsage(
    val id: String,
    val uplink: Long,
    val downlink: Long,
)

@Serializable
data class InboundUsage(
    val tag: String,
    val uplink: Long,
    val downlink: Long,
)

@Serializable
data class NodeStatsDto(
    val nodeId: String,
    val ts: String,
    val inbound: InboundUsage,
    val users: List<UserUsage>,
)

@Serializable
data class NodeStatusDto(
    val nodeId: String,
    val xrayUp: Boolean,
    val xrayVersion: String,
    val currentSha: String,
    val appliedAt: String,
    val prevSha: String?,
    val historyTail: List<String>,
)
