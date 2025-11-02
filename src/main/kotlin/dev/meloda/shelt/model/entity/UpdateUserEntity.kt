package dev.meloda.shelt.model.entity

import dev.meloda.shelt.common.Field
import dev.meloda.shelt.model.UserStatus
import kotlinx.datetime.Instant

data class UpdateUserEntity(
    val title: Field<String> = Field.Missing,
    val status: UserStatus? = null,
    val paying: Boolean? = null,
    val notifyDays: Field<String> = Field.Missing,
    val showQrCode: Boolean? = null,
    val expiredAt: Field<Instant> = Field.Missing,
    val totalTraffic: Field<Long> = Field.Missing,
    val price: Int? = null,
    val download: Long? = null,
    val upload: Long? = null,
)
