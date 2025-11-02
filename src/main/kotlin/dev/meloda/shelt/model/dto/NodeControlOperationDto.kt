package dev.meloda.shelt.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class NodeControlOperationDto(
    val operation: String,
)
