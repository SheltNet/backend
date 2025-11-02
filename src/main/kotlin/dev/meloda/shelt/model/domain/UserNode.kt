package dev.meloda.shelt.model.domain

import dev.meloda.shelt.model.dto.UserNodeDto
import java.util.*

data class UserNode(
    val id: UUID,
    val userId: UUID,
    val nodeId: UUID,
    val uuid: UUID,
    val email: String,
) {
    fun mapToDto(): UserNodeDto = UserNodeDto(
        id = id.toString(),
        userId = userId.toString(),
        nodeId = nodeId.toString(),
        uuid = uuid.toString(),
        email = email
    )
}
