package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.domain.*
import dev.meloda.shelt.model.dto.*
import dev.meloda.shelt.model.dto.node.NodeDto
import dev.meloda.shelt.model.dto.user.UserDto
import dev.meloda.shelt.model.entity.*
import dev.meloda.shelt.repository.*
import dev.meloda.shelt.validator.DatabaseValidator
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.async
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

class DatabaseController(
    validator: DatabaseValidator,
    private val inviteRepository: InviteRepository,
    private val userRepository: UserRepository,
    private val nodeRepository: NodeRepository,
    private val subscriptionsRepository: SubscriptionsRepository,
    private val userNodesRepository: UserNodesRepository,
    private val inviteNodeRepository: InviteNodeRepository,
) : Controller {

    override val basePath: String = "/db"
    override var validation: RouteValidation? = validator.setup()

    override fun Route.applyRoutes() {
        installValidation()

        get {
            with(call) {
                val invites = async {
                    inviteRepository.getAll()
                        .asSequence()
                        .map(InviteEntity::mapToDomain)
                        .map(Invite::mapToDto)
                        .toList()
                }.await()

                val nodes = async {
                    nodeRepository.getAll()
                        .asSequence()
                        .map(NodeEntity::mapToDomain)
                        .map(Node::mapToDto)
                        .toList()
                }.await()

                val users = async {
                    userRepository.getAll()
                        .asSequence()
                        .map(UserEntity::mapToDomain)
                        .map(User::mapToDto)
                        .toList()
                }.await()

                val subscriptions = async {
                    subscriptionsRepository.getAll()
                        .asSequence()
                        .map(SubscriptionEntity::mapToDomain)
                        .map(Subscription::mapToDto)
                        .toList()
                }.await()

                val userNode = async {
                    userNodesRepository.getAll()
                        .asSequence()
                        .map(UserNodeEntity::mapToDomain)
                        .map(UserNode::mapToDto)
                        .toList()
                }.await()

                val inviteNodes = async {
                    inviteNodeRepository.getAll()
                        .asSequence()
                        .map(InviteNodeEntity::mapToDomain)
                        .map(InviteNode::mapToDto)
                        .toList()
                }.await()

                call.respond(
                    ExportModel(
                        nodes = nodes,
                        invites = invites,
                        users = users,
                        subscriptions = subscriptions,
                        userNodeCredentials = userNode,
                        inviteNodes = inviteNodes
                    )
                )
            }
        }

        post {
            val body = call.receive<ImportModel>()

            inviteRepository.insertFull(body.invites.map(InviteDto::mapToEntity))
            userRepository.insertFull(body.users.map(UserDto::mapToEntity))
            nodeRepository.insertFull(body.nodes.map(NodeDto::mapToEntity))
            subscriptionsRepository.insertFull(body.subscriptions.map(SubscriptionDto::mapToEntity))
            userNodesRepository.insertFull(body.userNodeCredentials.map(UserNodeDto::mapToEntity))
            inviteNodeRepository.insertFull(body.inviteNodes.map(InviteNodeDto::mapToEntity))

            respondSuccess { true }
        }
        delete {
            newSuspendedTransaction {
                inviteNodeRepository.deleteAll()
                userNodesRepository.deleteAll()
                subscriptionsRepository.deleteAll()
                inviteRepository.deleteAll()
                nodeRepository.deleteAll()
                userRepository.deleteAll()
            }

            respondSuccess { true }
        }
    }
}
