package dev.meloda.shelt.xui.model

import kotlinx.serialization.Serializable

@Serializable
data class XUIResponse<T>(
    val success: Boolean,
    val msg: String,
    val obj: T?
)
