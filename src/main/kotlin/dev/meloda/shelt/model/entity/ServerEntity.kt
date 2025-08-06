package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.Server
import java.util.*

data class ServerEntity(
    val id: UUID,
    val locationIndex: Int,
    val url: String,
    val name: String,
    val port: Int,
    val path: String,
    val subsPath: String,
    val subsPort: Int,
    val cookie: String?,
    val ip: String
) {
    fun asPresentation(): Server = Server(
        id = id.toString(),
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
