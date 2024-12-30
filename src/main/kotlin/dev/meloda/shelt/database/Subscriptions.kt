package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.UUIDTable

object Subscriptions : UUIDTable() {
    val userId = integer("userId").references(Users.id)
    val subscription = text("subscription").uniqueIndex()
}