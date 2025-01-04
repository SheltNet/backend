package dev.meloda.shelt.xui.request

import dev.meloda.shelt.xui.model.XUIInbound
import dev.meloda.shelt.xui.model.XUIResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class GetInboundByIdRequest(private val client: HttpClient) {

    suspend operator fun invoke(
        baseUrl: String,
        inboundId: Int,
        cookie: String?
    ): Result<XUIResponse<XUIInbound>> {
        return kotlin.runCatching {
            client.get(urlString = "$baseUrl/panel/api/inbounds/get/$inboundId") {
                headers {
                    append("Cookie", cookie.orEmpty())
                }
            }.body()
        }
    }
}