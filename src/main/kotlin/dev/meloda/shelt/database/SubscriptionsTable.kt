package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.kotlin.datetime.CurrentTimestamp
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object SubscriptionsTable : UUIDTable("subscriptions") {
    val userId = reference(
        "user_id",
        UsersTable.id,
        onDelete = ReferenceOption.CASCADE
    )
    val nodeId = reference(
        "node_id",
        NodesTable.id,
        onDelete = ReferenceOption.CASCADE
    )
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
}
