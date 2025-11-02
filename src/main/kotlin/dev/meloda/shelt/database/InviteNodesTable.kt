package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.kotlin.datetime.CurrentTimestamp
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object InviteNodesTable : UUIDTable("invite_nodes") {
    val inviteId = reference(
        "invite_id",
        InvitesTable.id,
        onDelete = ReferenceOption.CASCADE
    )
    val nodeId = reference(
        "node_id",
        NodesTable.id,
        onDelete = ReferenceOption.CASCADE
    )
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
}
