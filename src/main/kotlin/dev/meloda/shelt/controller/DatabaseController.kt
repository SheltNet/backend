package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.ServerEntity
import dev.meloda.shelt.model.SubscriptionEntity
import dev.meloda.shelt.model.TokenEntity
import dev.meloda.shelt.model.UserEntity
import dev.meloda.shelt.service.ServerService
import dev.meloda.shelt.service.SubscriptionService
import dev.meloda.shelt.service.TokenService
import dev.meloda.shelt.service.UserService
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.async
import kotlinx.serialization.Serializable

class DatabaseController(
    private val serverService: ServerService,
    private val tokenService: TokenService,
    private val userService: UserService,
    private val subscriptionService: SubscriptionService,
) : Controller() {

    override fun Route.routes() {
        authenticate {
            route("/db") {
                get {
                    with(call) {
                        val servers = async { serverService.getAll() }.await()
                        val tokens = async { tokenService.getAll() }.await()
                        val users = async { userService.getAll() }.await()
                        val subscriptions = async { subscriptionService.getAll() }.await()

                        call.respond(
                            ExportModel(
                                users = users,
                                servers = servers,
                                subscriptions = subscriptions,
                                tokens = tokens
                            )
                        )
                    }
                }
                post {
                    val body = call.receive<ImportModel>()
                    body.servers?.let { servers -> serverService.insertAll(servers) }
                    body.tokens?.let { tokens -> tokenService.insertAll(tokens) }
                    body.users?.let { users -> userService.insertAll(users) }
                    body.subscriptions?.let { subscriptions -> subscriptionService.insertAll(subscriptions) }

                    respondSuccess { 1 }
                }
                delete {
                    subscriptionService.deleteAll()
                    userService.deleteAll()
                    tokenService.deleteAll()
                    serverService.deleteAll()

                    respondSuccess { 1 }
                }
            }
        }
    }
}

@Serializable
private data class ExportModel(
    val servers: List<ServerEntity>,
    val tokens: List<TokenEntity>,
    val users: List<UserEntity>,
    val subscriptions: List<SubscriptionEntity>,
)

@Serializable
private data class ImportModel(
    val servers: List<ServerEntity>?,
    val tokens: List<TokenEntity>?,
    val users: List<UserEntity>?,
    val subscriptions: List<SubscriptionEntity>?,
)
