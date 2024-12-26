package dev.meloda.vpn.database

import org.jetbrains.exposed.dao.id.UUIDTable

object Users : UUIDTable() {
    val telegramUserName = text("telegram_username").uniqueIndex()
    val secret = text("secret").uniqueIndex()
}