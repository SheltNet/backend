package dev.meloda.shelt.model

import kotlinx.serialization.Serializable

@Serializable
data class Client(
    val id: String,
    val email: String,
)
