package dev.meloda.shelt.model

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.entity.ServerEntity
import kotlinx.serialization.Serializable

@Serializable
data class Server(
    val id: String,
    val locationIndex: Int,
    val url: String,
    val name: String,
    val port: Int,
    val path: String,
    val subsPath: String,
    val subsPort: Int,
    val cookie: String?,
    val ip: String,
) {
    fun asEntity(): ServerEntity = ServerEntity(
        id = id.toUUID(),
        locationIndex = locationIndex,
        url = url,
        name = name,
        port = port,
        path = path,
        subsPath = subsPath,
        subsPort = subsPort,
        cookie = cookie,
        ip = ip
    )
}
