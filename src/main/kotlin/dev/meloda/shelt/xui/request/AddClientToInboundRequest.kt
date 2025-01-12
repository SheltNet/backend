package dev.meloda.shelt.xui.request

import dev.meloda.shelt.utils.Utils
import dev.meloda.shelt.xui.model.XUIClient
import dev.meloda.shelt.xui.model.XUIResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.*

class AddClientToInboundRequest(
    private val client: HttpClient,
    private val getInboundsRequest: GetInboundsRequest
) {

    suspend operator fun invoke(
        baseUrl: String,
        userToken: String,
        inboundId: Int?,
        cookie: String?
    ): Result<Pair<UUID, String>> {
        return kotlin.runCatching {
            val id = inboundId ?: getInboundsRequest.invoke(
                baseUrl = baseUrl,
                cookie = cookie
            ).getOrThrow().obj.orEmpty().firstOrNull { it.protocol == "vless" }?.id!!

            val clientId = UUID.randomUUID()
            val clientSub = Utils.generateRandomString(16)

            val response = client.post(urlString = "$baseUrl/panel/api/inbounds/addClient") {
                contentType(ContentType.Application.Json)
                setBody(
                    Body(
                        id = id,
                        settings = Json.encodeToString(
                            Settings(
                                clients = listOf(
                                    XUIClient(
                                        email = userToken,
                                        enable = true,
                                        expiryTime = 0,
                                        flow = "",
                                        id = clientId.toString(),
                                        reset = 0,
                                        subId = clientSub,
                                        tgId = "",
                                        totalGB = 0
                                    )
                                )
                            )
                        ),
                    )
                )
                headers {
                    append("Cookie", cookie.orEmpty())
                }
            }

            val body = response.body<XUIResponse<String>>()

            if (!body.success) throw IllegalStateException("wtf dude")

            clientId to clientSub
        }
    }
}

@Serializable
private data class Body(
    val id: Int,
    val settings: String
)

@Serializable
private data class Settings(
    val clients: List<XUIClient>
)

