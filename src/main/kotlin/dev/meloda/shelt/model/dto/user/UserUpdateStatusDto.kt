package dev.meloda.shelt.model.dto.user

import dev.meloda.shelt.common.Field.Missing.asField
import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.entity.UpdateUserEntity
import kotlinx.serialization.Serializable

@Serializable
data class UserUpdateStatusDto(val status: String) {
    fun mapToEntity(): UpdateUserEntity = UpdateUserEntity(status = UserStatus.valueOf(status).asField())
}
