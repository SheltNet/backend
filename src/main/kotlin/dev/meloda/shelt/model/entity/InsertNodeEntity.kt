package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.NodeLocation
import dev.meloda.shelt.model.NodeStatus

data class InsertNodeEntity(
    val name: String,
    val innerName: String,
    val ip: String,
    val port: Int,
    val apiPort: Int,
    val url: String,
    val location: NodeLocation? = null,
    val status: NodeStatus? = null,
    val realityDest: String? = null,
    val realityServerNames: String? = null,
    val realityPrivateKey: String,
    val realityPublicKey: String,
    val realityShortIds: String? = null,
    val flow: String? = null,
)
