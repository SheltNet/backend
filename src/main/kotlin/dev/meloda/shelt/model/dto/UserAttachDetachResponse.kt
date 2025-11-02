package dev.meloda.shelt.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserAttachDetachResponse(
    val userId: String,
    val nodeIds: List<String>,
)
