package dev.meloda.shelt.model.dto

import dev.meloda.shelt.model.dto.user.UserDto
import kotlinx.serialization.Serializable

@Serializable
data class UserWithNodesDto(
    val user: UserDto,
    val nodeIds: List<String>
)
