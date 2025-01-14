package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.UUIDTable

object Tokens : UUIDTable() {
    val token = text("token").uniqueIndex()
    val type = integer("type")
}
