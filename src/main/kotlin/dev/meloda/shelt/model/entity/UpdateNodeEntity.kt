package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.NodeLocation
import dev.meloda.shelt.model.NodeStatus

data class UpdateNodeEntity(
    val name: String? = null,
    val innerName: String? = null,
    val ip: String? = null,
    val port: Int? = null,
    val apiPort: Int? = null,
    val url: String? = null,
    val location: NodeLocation? = null,
    val status: NodeStatus? = null,
    val download: Long? = null,
    val upload: Long? = null,
    val realityDest: String? = null,
    val realityServerNames: String? = null,
    val realityPrivateKey: String? = null,
    val realityPublicKey: String? = null,
    val realityShortIds: String? = null,
    val flow: String? = null,
)
