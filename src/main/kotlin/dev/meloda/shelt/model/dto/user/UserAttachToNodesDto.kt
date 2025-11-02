package dev.meloda.shelt.model.dto.user

import kotlinx.serialization.Serializable

@Serializable
data class UserAttachToNodesDto(
    val nodeIds: List<String>,
)
