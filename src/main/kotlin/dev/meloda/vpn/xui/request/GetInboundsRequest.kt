package dev.meloda.vpn.xui.request

import dev.meloda.vpn.xui.model.XUIInbound
import dev.meloda.vpn.xui.model.XUIResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class GetInboundsRequest(private val client: HttpClient) {

    suspend operator fun invoke(baseUrl: String): Result<XUIResponse<List<XUIInbound>>> {
        return kotlin.runCatching {
            client.get(urlString = "$baseUrl/xui/API/inbounds") {
                contentType(ContentType.Application.Json)
            }.body()
        }
    }
}