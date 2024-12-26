package dev.meloda.vpn.xui.model

data class XUIResponse<T>(
    val success: Boolean,
    val msg: String,
    val obj: T?
)
