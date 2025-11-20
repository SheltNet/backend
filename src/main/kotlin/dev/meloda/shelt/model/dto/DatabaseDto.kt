package dev.meloda.shelt.model.dto

import dev.meloda.shelt.model.dto.node.NodeDto
import dev.meloda.shelt.model.dto.user.UserDto
import kotlinx.serialization.Serializable

@Serializable
data class ExportModel(
    val nodes: List<NodeDto>,
    val invites: List<InviteDto>,
    val users: List<UserDto>,
    val subscriptions: List<SubscriptionDto>,
    val userNodeCredentials: List<UserNodeDto>,
    val inviteNodes: List<InviteNodeDto>,
)

@Serializable
data class ImportModel(
    val nodes: List<NodeDto>,
    val invites: List<InviteDto>,
    val users: List<UserDto>,
    val subscriptions: List<SubscriptionDto>,
    val userNodeCredentials: List<UserNodeDto>,
    val inviteNodes: List<InviteNodeDto>,
)
