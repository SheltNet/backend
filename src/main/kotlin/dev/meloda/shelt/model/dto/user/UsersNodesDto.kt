package dev.meloda.shelt.model.dto.user

import kotlinx.serialization.Serializable

@Serializable
data class UsersNodesDto(
    val userIds: List<String>,
    val nodeIds: List<String>
)
