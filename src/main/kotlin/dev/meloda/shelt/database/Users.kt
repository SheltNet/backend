package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.IdTable

object Users : IdTable<Int>() {
    override val id = integer("telegram_id").uniqueIndex().entityId()
    val token = text("token").references(Tokens.token)

    override val primaryKey = PrimaryKey(id)
}