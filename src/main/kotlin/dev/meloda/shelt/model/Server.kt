package dev.meloda.shelt.model

import java.util.*

data class Server(
    val id: UUID,
    val location: ServerLocation,
    val url: String,
    val name: String,
    val port: Int,
    val subsPath: String,
    val subsPort: Int,
) {
    fun asEntity(): ServerEntity = ServerEntity(
        id = id,
        locationIndex = location.ordinal,
        url = url,
        name = name,
        port = port,
        subsPath = subsPath,
        subsPort = subsPort
    )
}