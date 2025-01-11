package dev.meloda.shelt.model

import dev.meloda.shelt.common.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.*

@Serializable
data class ServerEntity(
    @Serializable(with = UUIDSerializer::class) val id: UUID,
    val locationIndex: Int,
    val url: String,
    val name: String,
    val port: Int,
    val path: String,
    val subsPath: String,
    val subsPort: Int,
    val cookie: String?
) {
    fun asPresentation(): Server = Server(
        id = id,
        location = ServerLocation.entries[locationIndex],
        url = url,
        name = name,
        port = port,
        path = path,
        subsPath = subsPath,
        subsPort = subsPort,
        cookie = cookie
    )
}