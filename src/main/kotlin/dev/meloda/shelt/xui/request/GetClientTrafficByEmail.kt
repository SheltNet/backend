package dev.meloda.shelt.xui.request

import dev.meloda.shelt.xui.model.XUIClientStat
import dev.meloda.shelt.xui.model.XUIResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class GetClientTrafficByEmail(private val client: HttpClient) {

    suspend operator fun invoke(
        baseUrl: String,
        token: String,
        cookie: String?,
    ): Result<XUIResponse<XUIClientStat>> {
        return kotlin.runCatching {
            client.get(urlString = "$baseUrl/panel/api/inbounds/getClientTraffics/$token") {
                headers {
                    append("Cookie", cookie.orEmpty())
                }
            }.body()
        }
    }
}
