package dev.meloda.shelt.xui.model

import kotlinx.serialization.Serializable

@Serializable
data class XUIInboundStreamSettings(
//    val externalProxy: List<Any?>,
    val network: String,
    val realitySettings: RealitySettings,
    val security: String,
    val tcpSettings: TcpSettings
) {
    @Serializable
    data class RealitySettings(
        val dest: String,
        val maxClient: String,
        val maxTimediff: Int,
        val minClient: String,
        val privateKey: String,
        val serverNames: List<String>,
        val settings: Settings,
        val shortIds: List<String>,
        val show: Boolean,
        val xver: Int
    ) {
        @Serializable
        data class Settings(
            val fingerprint: String,
            val publicKey: String,
            val serverName: String,
            val spiderX: String
        )
    }

    @Serializable
    data class TcpSettings(
        val acceptProxyProtocol: Boolean,
        val header: Header
    ) {
        @Serializable
        data class Header(
            val type: String
        )
    }
}