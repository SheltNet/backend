package dev.meloda.shelt.model.dto.user

import dev.meloda.shelt.common.Field
import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.entity.UpdateUserEntity
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserDto(
    val title: Field<String> = Field.Missing,
    val status: String? = null,
    val paying: Boolean? = null,
    val notifyDays: Field<String> = Field.Missing,
    val showQrCode: Boolean? = null,
    val expiredAt: Field<String> = Field.Missing,
    val totalTraffic: Field<Long> = Field.Missing,
    val price: Int? = null,
    val download: Long? = null,
    val upload: Long? = null,
) {
    fun mapToEntity(): UpdateUserEntity = UpdateUserEntity(
        title = title,
        status = status?.let(UserStatus::valueOf),
        expiredAt = expiredAt.mapTo(Instant::parse),
        totalTraffic = totalTraffic,
        download = download,
        upload = upload,
        paying = paying,
        notifyDays = notifyDays,
        showQrCode = showQrCode,
        price = price,
    )
}
