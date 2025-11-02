package dev.meloda.shelt.model.entity

data class InsertUserEntity(
    val telegramId: Long,
    val title: String? = null,
    val paying: Boolean? = null,
    val notifyDays: String? = null,
    val expiredAt: String? = null,
    val totalTraffic: Long? = null
)
