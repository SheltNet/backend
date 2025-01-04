package dev.meloda.shelt.xui.request

import com.google.gson.Gson
import dev.meloda.shelt.xui.model.MappedInbound
import dev.meloda.shelt.xui.model.XUIInboundSettings
import dev.meloda.shelt.xui.model.XUIInboundStreamSettings
import dev.meloda.shelt.xui.model.XUIResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class DeleteClientFromInboundRequest(
    private val client: HttpClient,
    private val getInboundsRequest: GetInboundsRequest,
    private val getInboundByIdRequest: GetInboundByIdRequest
) {

    suspend operator fun invoke(
        baseUrl: String,
        userToken: String,
        inboundId: Int?,
        cookie: String?
    ): Result<Boolean> {
        return kotlin.runCatching {
            val id = inboundId ?: getInboundsRequest.invoke(
                baseUrl = baseUrl,
                cookie = cookie
            ).getOrThrow().obj.orEmpty().firstOrNull { it.protocol == "vless" }?.id!!

            val inbound = getInboundByIdRequest.invoke(
                baseUrl = baseUrl,
                inboundId = id,
                cookie = cookie
            ).getOrThrow().obj!!

            val mappedInbound = inbound.let {
                MappedInbound(
                    clientStats = emptyList(),
                    down = it.down,
                    enable = it.enable,
                    expiryTime = it.expiryTime,
                    id = it.id,
                    listen = it.listen,
                    port = it.port,
                    protocol = it.protocol,
                    remark = it.remark,
                    settings = Gson().fromJson(it.settings, XUIInboundSettings::class.java),
                    sniffing = it.sniffing,
                    streamSettings = Gson().fromJson(it.streamSettings, XUIInboundStreamSettings::class.java),
                    tag = it.tag,
                    total = it.total,
                    up = it.up
                )
            }

            val clientId = mappedInbound.settings.clients.first { it.email == userToken }.id

            val url = "$baseUrl/panel/api/inbounds/$id/delClient/$clientId"

            val response = client.post(urlString = url) {
                contentType(ContentType.Application.Json)
                headers {
                    append("Cookie", cookie.orEmpty())
                }
            }

            val body = response.body<XUIResponse<Any>>()

            if (!body.success) throw IllegalStateException("wtf dude")

            true
        }
    }
}