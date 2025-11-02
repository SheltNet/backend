package dev.meloda.shelt.model.dto.user

import dev.meloda.shelt.common.Field.Missing.asField
import dev.meloda.shelt.model.entity.UpdateUserEntity
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class UserUpdateExpiredAtDto(val expiredAt: String?) {
    fun mapToEntity(): UpdateUserEntity = UpdateUserEntity(expiredAt = expiredAt?.let(Instant::parse).asField())
}
