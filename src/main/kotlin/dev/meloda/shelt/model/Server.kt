package dev.meloda.shelt.model

import java.util.*

data class Server(
    val id: UUID,
    val location: ServerLocation,
    val url: String,
    val name: String,
    val port: Int,
    val path: String,
    val subsPath: String,
    val subsPort: Int,
    val cookie: String?
) {
    fun asEntity(): ServerEntity = ServerEntity(
        id = id,
        locationIndex = location.ordinal,
        url = url,
        name = name,
        port = port,
        path = path,
        subsPath = subsPath,
        subsPort = subsPort,
        cookie = cookie
    )
}