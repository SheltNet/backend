package dev.meloda.shelt.model

import kotlinx.serialization.Serializable

@Serializable
data class SocketEvent<T : Event>(
    val id: String,
    val kind: String,
    val event: T,
)
