package dev.meloda.shelt.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class NodeControlOperationResponse(
    val nodeId: String,
    val operation: String,
    val success: Boolean
)
