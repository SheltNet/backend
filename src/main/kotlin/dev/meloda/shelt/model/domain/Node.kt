package dev.meloda.shelt.model.domain

import dev.meloda.shelt.model.NodeLocation
import dev.meloda.shelt.model.NodeStatus
import dev.meloda.shelt.model.dto.node.NodeDto
import kotlinx.datetime.Instant
import java.util.*

data class Node(
    val id: UUID,
    val name: String,
    val innerName: String,
    val description: String?,
    val ip: String,
    val apiUrl: String,
    val apiPort: Int,
    val port: Int,
    val url: String,
    val autoDeploy: Boolean,
    val location: NodeLocation,
    val status: NodeStatus,
    val createdAt: Instant,
    val updatedAt: Instant?,
    val realityDest: String,
    val realityServerNames: String,
    val realityPrivateKey: String,
    val realityPublicKey: String,
    val realityShortIds: String,
    val flow: String,
    val download: Long,
    val upload: Long,
    val fingerprint: String?
) {
    fun mapToDto(): NodeDto = NodeDto(
        id = id.toString(),
        name = name,
        innerName = innerName,
        description = description,
        ip = ip,
        apiUrl = apiUrl,
        apiPort = apiPort,
        port = port,
        url = url,
        autoDeploy = autoDeploy,
        location = location.name,
        status = status.name,
        createdAt = createdAt.toString(),
        updatedAt = updatedAt?.toString(),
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
