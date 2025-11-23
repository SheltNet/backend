package dev.meloda.shelt.model.dto.node

import dev.meloda.shelt.common.Field
import dev.meloda.shelt.model.NodeLocation
import dev.meloda.shelt.model.NodeStatus
import dev.meloda.shelt.model.entity.UpdateNodeEntity
import kotlinx.serialization.Serializable

@Serializable
data class UpdateNodeDto(
    val name: Field<String> = Field.Missing,
    val innerName: Field<String> = Field.Missing,
    val description: Field<String?> = Field.Missing,
    val ip: Field<String> = Field.Missing,
    val apiUrl: Field<String> = Field.Missing,
    val apiPort: Field<Int> = Field.Missing,
    val port: Field<Int> = Field.Missing,
    val url: Field<String> = Field.Missing,
    val autoDeploy: Field<Boolean> = Field.Missing,
    val location: Field<String> = Field.Missing,
    val status: Field<String> = Field.Missing,
    val realityDest: Field<String> = Field.Missing,
    val realityServerNames: Field<String> = Field.Missing,
    val realityPrivateKey: Field<String> = Field.Missing,
    val realityPublicKey: Field<String> = Field.Missing,
    val realityShortIds: Field<String> = Field.Missing,
    val flow: Field<String> = Field.Missing,
    val download: Field<Long> = Field.Missing,
    val upload: Field<Long> = Field.Missing,
) {
    fun mapToEntity(): UpdateNodeEntity = UpdateNodeEntity(
        name = name,
        innerName = innerName,
        ip = ip,
        apiPort = apiPort,
        port = port,
        url = url,
        autoDeploy = autoDeploy,
        location = location.mapTo(NodeLocation::valueOf),
        status = status.mapTo(NodeStatus::valueOf),
        realityDest = realityDest,
        realityServerNames = realityServerNames,
        realityPrivateKey = realityPrivateKey,
        realityPublicKey = realityPublicKey,
        realityShortIds = realityShortIds,
        flow = flow,
        download = download,
        upload = upload,
        description = description,
        apiUrl = apiUrl
    )
}
