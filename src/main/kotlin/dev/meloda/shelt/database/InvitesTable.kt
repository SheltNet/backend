package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.CurrentTimestamp
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object InvitesTable : UUIDTable("invites") {
    val tokenSha256 = char("token_sha256", 64).uniqueIndex()
    val usedAt = timestamp("used_at").nullable()
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
    val updatedAt = timestamp("updated_at").nullable()
    val expiredAt = timestamp("expired_at")
    val attempts = integer("attempts").default(0)
    val totalTraffic = long("total_traffic").nullable()
    val configDurationDays = integer("config_duration_days").nullable()
    val title = text("title").nullable()
}
