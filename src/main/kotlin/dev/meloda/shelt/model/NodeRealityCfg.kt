package dev.meloda.shelt.model

data class NodeRealityCfg(
    val port: Int,
    val dest: String,
    val serverNames: List<String>,
    val privateKey: String,
    val shortIds: List<String>,
    val flow: String,
)
