package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.NodeLocation
import dev.meloda.shelt.model.NodeStatus

data class InsertNodeEntity(
    val innerName: String,
    val name: String,
    val description: String?,
    val ip: String,
    val port: Int,
    val apiUrl: String,
    val apiPort: Int,
    val url: String,
    val autoDeploy: Boolean? = null,
    val location: NodeLocation? = null,
    val status: NodeStatus? = null,
    val realityDest: String? = null,
    val realityServerNames: String? = null,
    val realityPrivateKey: String,
    val realityPublicKey: String,
    val realityShortIds: String? = null,
    val flow: String? = null,
)
