package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.UUIDTable

object Users : UUIDTable() {
    val telegramId = long("telegram_id").uniqueIndex()
    val token = text("token").references(Tokens.token).uniqueIndex()
    val state = integer("state")
}
