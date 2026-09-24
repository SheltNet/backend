package dev.meloda.shelt.model.dto.node

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.NodeLocation
import dev.meloda.shelt.model.NodeStatus
import dev.meloda.shelt.model.entity.InsertNodeEntity
import dev.meloda.shelt.model.entity.NodeEntity
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class NodeDto(
    val id: String,
    val name: String,
    val innerName: String,
    val description: String?,
    val ip: String,
    val apiUrl: String,
    val apiPort: Int,
    val port: Int,
    val url: String,
    val autoDeploy: Boolean,
    val location: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String?,
    val realityDest: String,
    val realityServerNames: String,
    val realityPrivateKey: String,
    val realityPublicKey: String,
    val realityShortIds: String,
    val flow: String,
    val download: Long,
    val upload: Long,
    val fingerprint: String?,
) {
    fun mapToEntity(): NodeEntity = NodeEntity(
        id = id.toUUID(),
        name = name,
        innerName = innerName,
        description = description,
        ip = ip,
        apiUrl = apiUrl,
        apiPort = apiPort,
        port = port,
        url = url,
        autoDeploy = autoDeploy,
        location = NodeLocation.valueOf(location),
        status = NodeStatus.valueOf(status),
        createdAt = Instant.parse(createdAt),
        updatedAt = updatedAt?.let(Instant::parse),
        realityDest = realityDest,
        realityServerNames = realityServerNames,
        realityPrivateKey = realityPrivateKey,
        realityPublicKey = realityPublicKey,
        realityShortIds = realityShortIds,
        flow = flow,
        download = download,
        upload = upload,
        fingerprint = fingerprint
    )
}

@Serializable
data class CreateNodeDto(
    val id: String? = null,
    val innerName: String,
    val name: String,
    val description: String?,
    val ip: String,
    val port: Int,
    val apiUrl: String,
    val apiPort: Int,
    val url: String,
    val location: String? = null,
    val status: String? = null,
    val realityDest: String? = null,
    val realityServerNames: String? = null,
    val realityPrivateKey: String,
    val realityPublicKey: String,
    val realityShortIds: String? = null,
    val flow: String? = null,
) {
    fun mapToEntity(): InsertNodeEntity = InsertNodeEntity(
        innerName = innerName,
        name = name,
        description = description,
        ip = ip,
        port = port,
        apiUrl = apiUrl,
        apiPort = apiPort,
        url = url,
        location = location?.let(NodeLocation::valueOf),
        status = status?.let(NodeStatus::valueOf),
        realityDest = realityDest,
        realityServerNames = realityServerNames,
        realityPrivateKey = realityPrivateKey,
        realityPublicKey = realityPublicKey,
        realityShortIds = realityShortIds,
        flow = flow
    )
}
