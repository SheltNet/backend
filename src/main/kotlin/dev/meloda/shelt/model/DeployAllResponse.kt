package dev.meloda.shelt.model

import kotlinx.serialization.Serializable

@Serializable
data class DeployAllResponse(
    val failed: List<FailedDeployResult>,
    val success: List<DeployNodeResult>
)

@Serializable
data class FailedDeployResult(
    val nodeId: String,
    val error: String
)

@Serializable
data class DeployNodeResult(
    val nodeId: String,
    val result: ApplyResult
)
