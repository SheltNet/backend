package dev.meloda.vpn.controller

import com.google.gson.Gson
import dev.meloda.vpn.base.Controller
import dev.meloda.vpn.config.Environment
import dev.meloda.vpn.model.ServerEntity
import dev.meloda.vpn.model.ServerLocation
import dev.meloda.vpn.service.ServerService
import dev.meloda.vpn.service.SubscriptionService
import dev.meloda.vpn.service.UserService
import dev.meloda.vpn.xui.model.MappedInbound
import dev.meloda.vpn.xui.model.XUIInboundSettings
import dev.meloda.vpn.xui.model.XUIInboundStreamSettings
import dev.meloda.vpn.xui.request.GetInboundByIdRequest
import dev.meloda.vpn.xui.request.GetInboundsRequest
import dev.meloda.vpn.xui.request.LogInRequest
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.*

class XUIController(
    private val logInRequest: LogInRequest,
    private val getInboundsRequest: GetInboundsRequest,
    private val getInboundByIdRequest: GetInboundByIdRequest,
    private val client: HttpClient,
    private val serverService: ServerService,
    private val subscriptionService: SubscriptionService,
    private val userService: UserService
) : Controller() {

    override fun Route.routes() {
//        get("/login") {
//            val params = call.request.queryParameters
//            val baseUrl = params["baseUrl"]!!
//            val userName = params["userName"]!!
//            val password = params["password"]!!
//
//            val response = logInRequest.invoke(
//                baseUrl = baseUrl,
//                userName = userName,
//                password = password
//            )
//
//            val isSuccess = response.isSuccess && response.getOrThrow().success
//            if (isSuccess) {
//                call.respondText { "Success: true" }
//            } else {
//                call.respondText { "Success: false\nMessage: ${response.getOrThrow().msg}" }
//            }
//        }

//        get("/inbounds") {
//            val params = call.request.queryParameters
//            val baseUrl = params["baseUrl"]!!
//
//            val response = getInboundsRequest.invoke(baseUrl = baseUrl)
//                .getOrThrow().obj!!.map {
//                    MappedInbound(
//                        clientStats = it.clientStats,
//                        down = it.down,
//                        enable = it.enable,
//                        expiryTime = it.expiryTime,
//                        id = it.id,
//                        listen = it.listen,
//                        port = it.port,
//                        protocol = it.protocol,
//                        remark = it.remark,
//                        settings = Gson().fromJson(it.settings, XUIInboundSettings::class.java),
//                        sniffing = it.sniffing,
//                        streamSettings = Gson().fromJson(it.streamSettings, XUIInboundStreamSettings::class.java),
//                        tag = it.tag,
//                        total = it.total,
//                        up = it.up
//                    )
//                }
//
//            call.respond(response)
//        }

//        get("/inbound/{id}") {
//            val inboundId = call.parameters["id"]?.toIntOrNull()!!
//            val baseUrl = call.request.queryParameters["baseUrl"]!!
//
//            val response = getInboundByIdRequest.invoke(
//                baseUrl = baseUrl,
//                inboundId = inboundId
//            ).getOrThrow()
//
//            val mappedResponse = response.obj?.let {
//                MappedInbound(
//                    clientStats = emptyList(),
//                    down = it.down,
//                    enable = it.enable,
//                    expiryTime = it.expiryTime,
//                    id = it.id,
//                    listen = it.listen,
//                    port = it.port,
//                    protocol = it.protocol,
//                    remark = it.remark,
//                    settings = Gson().fromJson(it.settings, XUIInboundSettings::class.java),
//                    sniffing = it.sniffing,
//                    streamSettings = Gson().fromJson(it.streamSettings, XUIInboundStreamSettings::class.java),
//                    tag = it.tag,
//                    total = it.total,
//                    up = it.up
//                )
//            } ?: response
//
//            call.respond(mappedResponse)
//        }

        get("/sub/{secret}") {
            coroutineScope {
                val secret = call.parameters["secret"]!!

                val user = userService.getBySecret(secret) ?: throw NullPointerException("Unknown secret. F off")
                val subscriptions = subscriptionService.getAllByUserId(user.id)

                if (subscriptions.isEmpty()) {
                    throw NullPointerException("No subs found")
                }

                val subIds = subscriptions.map { it.subscription }

                val jobs = serverService
                    .getAll()
                    .map(ServerEntity::asPresentation)
                    .map { server ->
                        subIds.map { subId ->
                            async(Dispatchers.IO) {
                                kotlin.runCatching {
                                    val url = "${server.url}:${server.subsPort}/${server.subsPath}/$subId?name=$subId"

                                    server to client.get(urlString = url).bodyAsText().trim()
                                }.getOrNull()
                            }
                        }
                    }

                val subs = kotlin.runCatching {
                    val responses = jobs.flatten().awaitAll()

                    responses.asSequence()
                        .filterNotNull()
                        .filterNot { (_, value) -> value.startsWith("404") || value.startsWith("Error") }
                        .map { (server, value) -> server to value.trim() }
                        .map { (server, value) -> server to Base64.getDecoder().decode(value).let(::String) }
                        .map { (server, value) -> server to value.replaceAfter("#", server.name) }
                        .map { (server, value) ->
                            "$value ${
                                when (server.location) {
                                    ServerLocation.UNKNOWN -> ""
                                    ServerLocation.GERMANY -> "%F0%9F%87%A9%F0%9F%87%AA"
                                    ServerLocation.FINLAND -> "%F0%9F%87%AB%F0%9F%87%AE"
                                }
                            }"
                        }.toList()
                }.fold(
                    onSuccess = { it },
                    onFailure = { error ->
                        error.printStackTrace()
                        emptyList()
                    }
                )

                val respondText = subs
                    .joinToString(separator = "\n")
                    .let { Base64.getEncoder().encode(it.toByteArray()).let(::String) }

                Environment.PROFILE_TITLE?.let { title ->
                    call.response.headers.append("profile-title", title)
                }
                Environment.PROFILE_UPDATE_INTERVAL?.let { interval ->
                    call.response.headers.append("profile-update-interval", interval.toString())
                }

                // TODO: 26.12.2024, Danil Nikolaev: return info
//                val upload = 0
//                val download = 0
//                val total = 0
//                val expire = 0

//                call.response.headers.append("subscription-userinfo", "upload=$upload; download=$download; total=$total; expire=$expire")
                /*
                    < profile-web-page-url: https://t.me/
                    < support-url: https://t.me/
                    < profile-title: meloda-vpn
                    < profile-update-interval: 4
                    < subscription-userinfo: upload=0; download=75415; total=42949672960
                    < expires: Wed, 25 Dec 2024 19:03:53 GMT
                 */

                call.respondText { respondText }
            }
        }
    }
}