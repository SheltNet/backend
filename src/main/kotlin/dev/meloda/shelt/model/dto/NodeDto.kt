package dev.meloda.shelt.model.dto

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.NodeLocation
import dev.meloda.shelt.model.NodeStatus
import dev.meloda.shelt.model.entity.InsertNodeEntity
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.model.entity.UpdateNodeEntity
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
        upload = upload
    )
}

@Serializable
data class UpdateNodeDto(
    val name: String? = null,
    val innerName: String? = null,
    val ip: String? = null,
    val port: Int? = null,
    val apiPort: Int? = null,
    val url: String? = null,
    val location: String? = null,
    val status: String? = null,
    val download: Long? = null,
    val upload: Long? = null,
    val realityDest: String? = null,
    val realityServerNames: String? = null,
    val realityPrivateKey: String? = null,
    val realityPublicKey: String? = null,
    val realityShortIds: String? = null,
    val flow: String? = null,
) {
    fun mapToEntity(): UpdateNodeEntity = UpdateNodeEntity(
        name = name,
        innerName = innerName,
        ip = ip,
        apiPort = apiPort,
        port = port,
        url = url,
        location = location?.let(NodeLocation::valueOf),
        status = status?.let(NodeStatus::valueOf),
        realityDest = realityDest,
        realityServerNames = realityServerNames,
        realityPrivateKey = realityPrivateKey,
        realityPublicKey = realityPublicKey,
        realityShortIds = realityShortIds,
        flow = flow,
        download = download,
        upload = upload
    )
}

@Serializable
data class CreateNodeDto(
    val id: String? = null,
    val name: String,
    val innerName: String,
    val ip: String,
    val port: Int,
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
        name = name,
        innerName = innerName,
        ip = ip,
        port = port,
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
