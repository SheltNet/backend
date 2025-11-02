package dev.meloda.shelt.model.dto.event

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class EventDto(
    val kind: String,
    val body: JsonElement,
)
