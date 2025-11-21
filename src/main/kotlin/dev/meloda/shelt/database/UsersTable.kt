package dev.meloda.shelt.database

import dev.meloda.shelt.model.UserStatus
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.CurrentTimestamp
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object UsersTable : UUIDTable("users") {
    val telegramId = long("telegram_id").uniqueIndex()
    val title = text("title").nullable()
    val status = enumeration<UserStatus>("status").default(UserStatus.ACTIVE)
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
    val registeredAt = timestamp("registered_at").defaultExpression(CurrentTimestamp)
    val updatedAt = timestamp("updated_at").nullable()
    val expiredAt = timestamp("expired_at").nullable()
    val totalTraffic = long("total_traffic").nullable()
    val download = long("download").default(0)
    val upload = long("upload").default(0)
    val paying = bool("paying").default(true)
    val notifyDays = text("notify_days").nullable().default("0")
    val showQr = bool("show_qr").default(true)
    val hwids = text("hwids").nullable().default(null)
}
