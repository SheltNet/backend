package dev.meloda.shelt.model.dto.user

import kotlinx.serialization.Serializable

@Serializable
data class UserDetachFromNodesDto(
    val nodeIds: List<String>,
)
