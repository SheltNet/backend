package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.domain.UserNode
import java.util.*

data class UserNodeEntity(
    val id: UUID,
    val userId: UUID,
    val nodeId: UUID,
    val uuid: UUID,
    val email: String,
) {
    fun mapToDomain(): UserNode = UserNode(
        id = id,
        userId = userId,
        nodeId = nodeId,
        uuid = uuid,
        email = email
    )
}
