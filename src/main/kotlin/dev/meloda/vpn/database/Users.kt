package dev.meloda.vpn.database

import org.jetbrains.exposed.sql.Table

object Users : Table() {
    val id = integer("id").uniqueIndex().entityId()
    val secret = text("secret").uniqueIndex()

    override val primaryKey = PrimaryKey(id)
}