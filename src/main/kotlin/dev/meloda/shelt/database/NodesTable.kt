package dev.meloda.shelt.database

import dev.meloda.shelt.model.NodeLocation
import dev.meloda.shelt.model.NodeStatus
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.CurrentTimestamp
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object NodesTable : UUIDTable("nodes") {
    val innerName = text("inner_name")
    val name = text("name")
    val description = text("description").nullable()
    val ip = text("ip")
    val port = integer("port").default(443)
    val apiUrl = text("api_url")
    val apiPort = integer("api_port").default(45021)
    val url = text("url")
    val autoDeploy = bool("auto_deploy").default(true)
    val location = enumeration<NodeLocation>("location").default(NodeLocation.UNKNOWN)
    val status = enumeration<NodeStatus>("status").default(NodeStatus.UNKNOWN)
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
    val updatedAt = timestamp("updated_at").nullable()

    val realityDest = varchar("reality_dest", 255)
        .default("www.google.com:443")
    val realityServerNames = varchar("reality_server_names", 512)
        .default("google.com")
    val realityPrivateKey = varchar("reality_private_key", 128)
    val realityPublicKey = varchar("reality_public_key", 128)
    val realityShortIds = varchar("reality_short_ids", 256)
    val flow = varchar("flow", 64).default("xtls-rprx-vision")
    val download = long("download").default(0)
    val upload = long("upload").default(0)
    val fingerprint = text("fingerprint").nullable().default("chrome")
}
