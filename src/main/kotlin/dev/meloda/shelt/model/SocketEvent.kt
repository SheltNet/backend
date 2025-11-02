package dev.meloda.shelt.model

import kotlinx.serialization.Serializable

@Serializable
data class SocketEvent<T : BotEvent>(
    val id: String,
    val kind: EventKind,
    val event: T,
)
