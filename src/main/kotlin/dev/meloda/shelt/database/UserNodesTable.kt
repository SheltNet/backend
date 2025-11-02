package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.ReferenceOption

object UserNodesTable : UUIDTable("user_node_credentials") {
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
    val uuid = uuid("uuid")
    val email = varchar("email", 255)

    init {
        uniqueIndex("ux_unc_node_email", nodeId, email)
        uniqueIndex("ux_unc_node_uuid", nodeId, uuid)
        index("idx_unc_user", false, userId)
    }
}
