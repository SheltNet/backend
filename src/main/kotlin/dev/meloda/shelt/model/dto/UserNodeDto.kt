package dev.meloda.shelt.model.dto

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.entity.UserNodeEntity
import kotlinx.serialization.Serializable

@Serializable
data class UserNodeDto(
    val id: String,
    val userId: String,
    val nodeId: String,
    val uuid: String,
    val email: String,
) {
    fun mapToEntity(): UserNodeEntity = UserNodeEntity(
        id = id.toUUID(),
        userId = userId.toUUID(),
        nodeId = nodeId.toUUID(),
        uuid = uuid.toUUID(),
        email = email
    )
}
