package dev.meloda.shelt.xui.request

import dev.meloda.shelt.xui.model.XUIInbound
import dev.meloda.shelt.xui.model.XUIResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class GetInboundByIdRequest(private val client: HttpClient) {

    suspend operator fun invoke(baseUrl: String, inboundId: Int): Result<XUIResponse<XUIInbound>> {
        return kotlin.runCatching {
            client.get(urlString = "$baseUrl/xui/API/inbounds/get/$inboundId").body()
        }
    }
}