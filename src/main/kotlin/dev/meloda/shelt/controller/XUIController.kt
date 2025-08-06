package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.model.ServerLocation
import dev.meloda.shelt.model.entity.ServerEntity
import dev.meloda.shelt.service.ServerService
import dev.meloda.shelt.service.SubscriptionService
import dev.meloda.shelt.service.UserService
import dev.meloda.shelt.xui.model.MappedInbound
import dev.meloda.shelt.xui.model.XUIClientStat
import dev.meloda.shelt.xui.model.XUIInboundSettings
import dev.meloda.shelt.xui.model.XUIInboundStreamSettings
import dev.meloda.shelt.xui.request.*
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.*

class XUIController(
    private val json: Json,
    private val client: HttpClient,
    private val serverService: ServerService,
    private val subscriptionService: SubscriptionService,
    private val userService: UserService,
    private val logInRequest: LogInRequest,
    private val getInboundsRequest: GetInboundsRequest,
    private val getInboundByIdRequest: GetInboundByIdRequest,
    private val addClientToInboundRequest: AddClientToInboundRequest,
    private val deleteClientFromInboundRequest: DeleteClientFromInboundRequest,
    private val getOnlineClientsRequest: GetOnlineClientsRequest,
    private val getClientTrafficByEmail: GetClientTrafficByEmail,
) : Controller() {

    override fun Route.routes() {
        authenticate {
            post("/login") {
                val body = call.receive<Login>()

                val servers = body.serverIds.map { serverId ->
                    serverService.getById(serverId.toUUID())!!
                }

                val jobs = servers.mapIndexed { index, server ->
                    val userName = body.userNames[index]
                    val password = body.passwords[index]
                    val baseUrl = "${server.url}:${server.port}/${server.path}"

                    call.async {
                        server to logInRequest.invoke(
                            baseUrl = baseUrl,
                            userName = userName,
                            password = password
                        ).getOrThrow()
                    }
                }

                val results = jobs.awaitAll()
                results.forEach { (server, pair) ->
                    serverService.update(
                        server.id,
                        server.copy(cookie = pair.second)
                    )
                }

                if (results.asSequence()
                        .map { it.second.first }
                        .map { it.success }
                        .none { !it }
                ) {
                    call.respondText { "Success: true" }
                } else {
                    call.respondText { "Success: false. Why? I don't know" }
                }
            }

            route("inbounds") {
                get {
                    val params = call.request.queryParameters
                    val serverId = params["serverId"]?.let(UUID::fromString)!!
                    val server = serverService.getById(serverId)!!
                    val baseUrl = "${server.url}:${server.port}/${server.path}"

                    val response = getInboundsRequest.invoke(
                        baseUrl = baseUrl,
                        cookie = server.cookie
                    )
                        .getOrThrow().obj!!.map {
                            MappedInbound(
                                clientStats = it.clientStats,
                                down = it.down,
                                enable = it.enable,
                                expiryTime = it.expiryTime,
                                id = it.id,
                                listen = it.listen,
                                port = it.port,
                                protocol = it.protocol,
                                remark = it.remark,
                                settings = json.decodeFromString<XUIInboundSettings>(it.settings),
                                sniffing = it.sniffing,
                                streamSettings = it.streamSettings?.let {
                                    json.decodeFromString<XUIInboundStreamSettings>(it)
                                },
                                tag = it.tag,
                                total = it.total,
                                up = it.up
                            )
                        }

                    respondSuccess { response }
                }

                get("{id}") {
                    val params = call.request.queryParameters
                    val inboundId = call.parameters["id"]?.toIntOrNull()!!
                    val serverId = params["serverId"]?.let(UUID::fromString)!!
                    val server = serverService.getById(serverId)!!
                    val baseUrl = "${server.url}:${server.port}/${server.path}"

                    val response = getInboundByIdRequest.invoke(
                        baseUrl = baseUrl,
                        inboundId = inboundId,
                        cookie = server.cookie
                    ).getOrThrow()

                    val mappedResponse = response.obj?.let {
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
                            settings = json.decodeFromString<XUIInboundSettings>(it.settings),
                            sniffing = it.sniffing,
                            streamSettings = it.streamSettings?.let {
                                json.decodeFromString<XUIInboundStreamSettings>(it)
                            },
                            tag = it.tag,
                            total = it.total,
                            up = it.up
                        )
                    } ?: response

                    respondSuccess { mappedResponse }
                }
                route("clients") {
                    route("{token}") {
                        get("info") {
                            coroutineScope {
                                val token = call.parameters["token"]!!
                                userService.getByToken(token) ?: throw NullPointerException("Unknown token. F off")

                                val jobs = serverService
                                    .getAll()
                                    .map(ServerEntity::asPresentation)
                                    .map { server ->
                                        async(Dispatchers.IO) {
                                            kotlin.runCatching {
                                                val baseUrl = "${server.url}:${server.port}/${server.path}"
                                                val response = getClientTrafficByEmail.invoke(
                                                    baseUrl = baseUrl,
                                                    token = token,
                                                    cookie = server.cookie
                                                ).getOrThrow()

                                                response.obj
                                            }.getOrNull()
                                        }
                                    }

                                val stats = jobs.awaitAll().filterNotNull()

                                val upload = stats.sumOf(XUIClientStat::up)
                                val download = stats.sumOf(XUIClientStat::down)
                                val expireTime = stats
                                    .map(XUIClientStat::expiryTime)
                                    .filter { it > 0 }
                                    .minOfOrNull { it }

                                respondSuccess {
                                    ClientInfo(
                                        expireTime = expireTime,
                                        totalDownloadedBytes = download,
                                        totalUploadedBytes = upload
                                    )
                                }
                            }
                        }
                    }
                }

                post {
                    val body = call.receive<CreateClient>()
                    val servers = body.serverIds.map { serverService.getById(it.toUUID())!! }

                    val jobs = servers.map { server ->
                        val baseUrl = "${server.url}:${server.port}/${server.path}"

                        call.async {
                            val (clientId, clientSub) = addClientToInboundRequest.invoke(
                                baseUrl = baseUrl,
                                userToken = body.userToken,
                                inboundId = body.inboundId,
                                cookie = server.cookie
                            ).getOrThrow()

                            CreateClientResponse(
                                clientId = clientId.toString(),
                                clientSub = clientSub
                            )
                        }
                    }

                    val responses = jobs.awaitAll()
                    respondSuccess { responses }
                }

                post("delclient/{token}") {
                    val userToken = call.parameters["token"]!!
                    val body = call.receive<DeleteClient>()

                    val servers = if (body.full == true) {
                        serverService.getAll()
                    } else {
                        body.serverIds!!.map { serverService.getById(it.toUUID())!! }
                    }

                    val jobs = servers.map { server ->
                        val baseUrl = "${server.url}:${server.port}/${server.path}"

                        call.async {
                            deleteClientFromInboundRequest.invoke(
                                baseUrl = baseUrl,
                                userToken = userToken,
                                inboundId = body.inboundId,
                                cookie = server.cookie
                            ).getOrThrow()
                        }
                    }

                    val responses = jobs.awaitAll()
                    respondSuccess { responses.none { !it } }
                }

                post("online") {
                    val body = call.receive<Online>()
                    val server = serverService.getById(body.serverId.toUUID())!!
                    val baseUrl = "${server.url}:${server.port}/${server.path}"
                    val response = getOnlineClientsRequest.invoke(
                        baseUrl = baseUrl,
                        cookie = server.cookie
                    ).getOrThrow()

                    respondSuccess { response.obj.orEmpty() }
                }
            }
        }

        get("/sub/{token}") {
            coroutineScope {
                val token = call.parameters["token"]!!

                val user = userService.getByToken(token) ?: throw NullPointerException("Unknown token. F off")
                val subscriptions = subscriptionService.getAllByUserId(user.id)

                if (subscriptions.isEmpty()) {
                    call.respondText { "" }
                    return@coroutineScope
                }

                val subIds = subscriptions.map { it.subscription }

                val jobs = serverService
                    .getAll()
                    .map(ServerEntity::asPresentation)
                    .map { server ->
                        subIds.map { subId ->
                            async(Dispatchers.IO) {
                                kotlin.runCatching {
                                    // TODO: 06-Aug-25, Danil Nikolaev: make it normal
                                    val url = "${
                                        server.url
                                            .replace("http://", "http://s")
                                            .replace("https://", "https://s")
                                    }:${server.subsPort}/${server.subsPath}/$subId"

                                    val response = client.get(urlString = url)

                                    val profileInfoHeader = response.headers["Subscription-Userinfo"]
                                    server to response.bodyAsText().trim()
                                    Triple(server, response.bodyAsText().trim(), profileInfoHeader)
                                }.getOrNull()
                            }
                        }
                    }

                val profileInfos = mutableListOf<ProfileInfo>()

                val subs = kotlin.runCatching {
                    val responses = jobs.flatten().awaitAll()

                    kotlin.runCatching {
                        responses.filterNotNull().forEach { (_, _, info) ->
                            info?.let {
                                val (upload, download, total, expire) = info
                                    .split(";")
                                    .map(String::trim)
                                    .map { string -> string.split("=")[1] }
                                    .mapNotNull { it.toLongOrNull() }

                                profileInfos.add(
                                    ProfileInfo(
                                        upload = upload,
                                        download = download,
                                        total = total,
                                        expire = expire
                                    )
                                )
                            }
                        }
                    }

                    responses.asSequence()
                        .filterNotNull()
                        .filterNot { (_, value, _) -> value.startsWith("404") || value.startsWith("Error") }
                        .map { (server, value) -> server to value.trim() }
                        .map { (server, value) -> server to Base64.getDecoder().decode(value).let(::String) }
                        // TODO: 07-Aug-25, Danil Nikolaev: remove and make normal
                        .map { (server, value) ->
                            val newValue = value.replaceRange(
                                value.indexOf("@")..value.indexOf("?"),
                                "@${server.url.replace("https://", "").replace("http://", "")}:443?"
                            )

                            server to newValue
                        }
                        .map { (server, value) -> server to value.replaceAfter("#", server.name) }
                        .map { (server, value) ->
                            "$value ${
                                when (server.locationIndex.let { ServerLocation.entries[it] }) {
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

                val headersMap = mutableMapOf<String, String>()

                Environment.PROFILE_TITLE?.let { title ->
                    headersMap += "profile-title" to title
                }
                Environment.PROFILE_UPDATE_INTERVAL?.let { interval ->
                    headersMap += "profile-update-interval" to interval.toString()
                }

                val upload = profileInfos.sumOf(ProfileInfo::upload)
                val download = profileInfos.sumOf(ProfileInfo::download)
                val total = profileInfos
                    .map { it.total }
                    .filter { it > 0 }
                    .minOfOrNull { it } ?: 0

                val expire = profileInfos
                    .map { it.expire }
                    .filter { it > 0 }
                    .minOfOrNull { it } ?: 0

                headersMap += "subscription-userinfo" to "upload=$upload;download=$download;total=$total;expire=$expire"

                headersMap.forEach { (key, value) ->
                    call.response.headers.append(
                        name = key,
                        value = value
                    )
                }

                call.respondText { respondText }
            }
        }
    }
}

private data class ProfileInfo(
    val upload: Long,
    val download: Long,
    val total: Long,
    val expire: Long,
)

@Serializable
private data class Login(
    val serverIds: List<String>,
    val userNames: List<String>,
    val passwords: List<String>,
)

@Serializable
private data class CreateClient(
    val serverIds: List<String>,
    val userToken: String,
    val inboundId: Int? = null,
)

@Serializable
private data class CreateClientResponse(
    val clientId: String,
    val clientSub: String,
)

@Serializable
private data class DeleteClient(
    val serverIds: List<String>? = null,
    val full: Boolean? = null,
    val inboundId: Int? = null,
)

@Serializable
private data class Online(
    val serverId: String,
)

@Serializable
private data class ClientInfo(
    val expireTime: Long?,
    val totalDownloadedBytes: Long,
    val totalUploadedBytes: Long,
)
