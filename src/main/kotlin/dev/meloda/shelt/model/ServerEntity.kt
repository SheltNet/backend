package dev.meloda.shelt.model

import java.util.*

data class ServerEntity(
    val id: UUID,
    val locationIndex: Int,
    val url: String,
    val name: String,
    val port: Int,
    val subsPath: String,
    val subsPort: Int
) {
    fun asPresentation(): Server = Server(
        id = id,
        location = ServerLocation.entries[locationIndex],
        url = url,
        name = name,
        port = port,
        subsPath = subsPath,
        subsPort = subsPort
    )
}