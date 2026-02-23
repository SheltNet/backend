package dev.meloda.shelt.model.dto.user

import dev.meloda.shelt.common.Field
import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.entity.UpdateUserEntity
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserDto(
    val title: Field<String> = Field.Missing,
    val status: Field<String> = Field.Missing,
    val paying: Field<Boolean> = Field.Missing,
    val notifyDays: Field<String> = Field.Missing,
    val showQrCode: Field<Boolean> = Field.Missing,
    val expiredAt: Field<String> = Field.Missing,
    val totalTraffic: Field<Long> = Field.Missing,
    val price: Field<Int> = Field.Missing,
    val download: Field<Long> = Field.Missing,
    val upload: Field<Long> = Field.Missing,
    val hwIds: Field<String?> = Field.Missing
) {
    fun mapToEntity(): UpdateUserEntity = UpdateUserEntity(
        title = title,
        status = status.mapTo(UserStatus::valueOf),
        expiredAt = expiredAt.mapTo(Instant::parse),
        totalTraffic = totalTraffic,
        download = download,
        upload = upload,
        paying = paying,
        notifyDays = notifyDays,
        showQrCode = showQrCode,
        price = price,
        hwIds = hwIds
    )
}
