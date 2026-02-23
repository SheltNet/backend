package dev.meloda.shelt.model.entity

import dev.meloda.shelt.common.Field
import dev.meloda.shelt.model.UserStatus
import kotlinx.datetime.Instant

data class UpdateUserEntity(
    val title: Field<String> = Field.Missing,
    val status: Field<UserStatus> = Field.Missing,
    val paying: Field<Boolean> = Field.Missing,
    val notifyDays: Field<String> = Field.Missing,
    val showQrCode: Field<Boolean> = Field.Missing,
    val expiredAt: Field<Instant> = Field.Missing,
    val totalTraffic: Field<Long> = Field.Missing,
    val price: Field<Int> = Field.Missing,
    val download: Field<Long> = Field.Missing,
    val upload: Field<Long> = Field.Missing,
    val hwIds: Field<String?> = Field.Missing,
)
