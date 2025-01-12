package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.Server
import dev.meloda.shelt.model.Subscription
import dev.meloda.shelt.model.Token
import dev.meloda.shelt.model.User
import dev.meloda.shelt.model.entity.ServerEntity
import dev.meloda.shelt.model.entity.SubscriptionEntity
import dev.meloda.shelt.model.entity.TokenEntity
import dev.meloda.shelt.model.entity.UserEntity
import dev.meloda.shelt.model.validation.*
import dev.meloda.shelt.service.ServerService
import dev.meloda.shelt.service.SubscriptionService
import dev.meloda.shelt.service.TokenService
import dev.meloda.shelt.service.UserService
import dev.meloda.shelt.validator.DatabaseValidator
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.async
import kotlinx.serialization.Serializable

class DatabaseController(
    private val validator: DatabaseValidator,
    private val serverService: ServerService,
    private val tokenService: TokenService,
    private val userService: UserService,
    private val subscriptionService: SubscriptionService,
) : Controller() {

    override var validation: RouteValidation? = {
        validate<ImportModel> { model ->
            validator.validate(
                DatabaseValidationModel(
                    servers = model.servers?.map { body ->
                        ServerValidationModel(
                            id = body.id,
                            locationIndex = body.locationIndex,
                            url = body.url,
                            name = body.name,
                            port = body.port,
                            path = body.path,
                            subsPath = body.subsPath,
                            subsPort = body.subsPort,
                            cookie = body.cookie
                        )
                    },
                    tokens = model.tokens?.map { body ->
                        TokenValidationModel(
                            id = body.id,
                            token = body.token
                        )
                    },
                    users = model.users?.map { body ->
                        UserValidationModel(
                            id = body.id,
                            token = body.token,
                            state = body.state
                        )
                    },
                    subscriptions = model.subscriptions?.map { body ->
                        SubscriptionValidationModel(
                            id = body.id,
                            userToken = body.userId,
                            subscription = body.subscription
                        )
                    }
                )
            )
        }
    }

    override fun Route.routes() {
        authenticate {
            route("/db") {
                installValidation()

                get {
                    with(call) {
                        val servers = async { serverService.getAll() }.await()
                        val tokens = async { tokenService.getAll() }.await()
                        val users = async { userService.getAll() }.await()
                        val subscriptions = async { subscriptionService.getAll() }.await()

                        call.respond(
                            ExportModel(
                                servers = servers.map(ServerEntity::asPresentation),
                                tokens = tokens.map(TokenEntity::asPresentation),
                                users = users.map(UserEntity::asPresentation),
                                subscriptions = subscriptions.map(SubscriptionEntity::asPresentation)
                            )
                        )
                    }
                }
                post {
                    val body = call.receive<ImportModel>()
                    body.servers?.let { servers -> serverService.insertAll(servers.map(Server::asEntity)) }
                    body.tokens?.let { tokens -> tokenService.insertAll(tokens.map(Token::asEntity)) }
                    body.users?.let { users -> userService.insertAll(users.map(User::asEntity)) }
                    body.subscriptions?.let { subscriptions -> subscriptionService.insertAll(subscriptions.map(Subscription::asEntity)) }

                    respondSuccess { true }
                }
                delete {
                    subscriptionService.deleteAll()
                    userService.deleteAll()
                    tokenService.deleteAll()
                    serverService.deleteAll()

                    respondSuccess { true }
                }
            }
        }
    }
}

@Serializable
private data class ExportModel(
    val servers: List<Server>,
    val tokens: List<Token>,
    val users: List<User>,
    val subscriptions: List<Subscription>,
)

@Serializable
private data class ImportModel(
    val servers: List<Server>? = null,
    val tokens: List<Token>? = null,
    val users: List<User>? = null,
    val subscriptions: List<Subscription>? = null,
)
