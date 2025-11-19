package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.*
import dev.meloda.shelt.database.SubscriptionsTable
import dev.meloda.shelt.database.UserNodesTable
import dev.meloda.shelt.model.domain.User
import dev.meloda.shelt.model.dto.UserAttachDetachResponse
import dev.meloda.shelt.model.dto.UserWithNodesDto
import dev.meloda.shelt.model.dto.user.*
import dev.meloda.shelt.model.entity.*
import dev.meloda.shelt.repository.*
import dev.meloda.shelt.utils.Utils.sha256
import dev.meloda.shelt.validator.UserValidator
import io.ktor.http.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.server.util.*
import kotlinx.datetime.Clock
import org.jetbrains.exposed.sql.batchInsert
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.util.*
import kotlin.time.Duration.Companion.days

class UserController(
    validator: UserValidator,
    private val userRepository: UserRepository,
    private val inviteRepository: InviteRepository,
    private val nodeRepository: NodeRepository,
    private val nodeDeployManager: NodeDeployManager,
    private val subscriptionsRepository: SubscriptionsRepository,
    private val userNodesRepository: UserNodesRepository,
    private val userStatusManager: UserStatusManager,
) : Controller {

    override val basePath: String = "/users"
    override var validation: RouteValidation? = validator.setup()

    override fun Route.applyRoutes() {
        installValidation()

        get {
            val withNodes = call.request.queryParameters["withNodes"]?.toBooleanStrictOrNull() ?: false

            if (!withNodes) {
                val users = userRepository.getAll()
                    .asSequence()
                    .map(UserEntity::mapToDomain)
                    .map(User::mapToDto)
                    .toList()

                respondSuccess { users }
            } else {
                val users = userRepository.getAll()
                val userNodeEntities = userNodesRepository.getAllByUsers(users.map(UserEntity::id))

                val usersWithNodeIds = users.map { user ->
                    UserWithNodesDto(
                        user = user.mapToDomain().mapToDto(),
                        nodeIds = userNodeEntities
                            .filter { it.userId == user.id }
                            .map(UserNodeEntity::nodeId)
                            .map(UUID::toString)
                    )
                }

                respondSuccess { usersWithNodeIds }
            }
        }
        get("tgId/{tgId}") {
            val telegramId = call.parameters.getOrFail("tgId").asLong()
            val user = userRepository.getByTelegramId(telegramId)?.mapToDomain()?.mapToDto()
            respondSuccess { user }
        }
        post {
            val body = call.receive<CreateUserDto>()
            val id = userRepository.insert(body.mapToEntity()).toString()
            respondSuccess(HttpStatusCode.Created) { id }
        }
        route("batch") {
            post {
                val bodies = call.receive<List<CreateUserDto>>()
                val ids = userRepository.insertAll(bodies.map(CreateUserDto::mapToEntity)).map(UUID::toString)
                respondSuccess(HttpStatusCode.Created) { ids }
            }
            post("import") {
                val body = call.receive<BatchImportUserDto>()
                val ids = userRepository.insertFull(body.users.map(UserDto::mapToEntity)).map(UUID::toString)
                respondSuccess(HttpStatusCode.Created) { ids }
            }

            route("nodes") {
                post {
                    val body = call.receive<UsersNodesDto>()

                    val userIds = body.userIds.map(String::toUUID).ifEmpty {
                        throw BadRequestException("userIds must not be empty")
                    }

                    val nodeIds = body.nodeIds.map(String::toUUID).ifEmpty {
                        throw BadRequestException("nodeIds must not be empty")
                    }

                    val missingUserIds = userRepository.existsAll(userIds)
                    if (missingUserIds.isNotEmpty()) {
                        throw NotFoundException("Users with ids [${missingUserIds.joinToString()}] not found")
                    }

                    val missingNodeIds = nodeRepository.existsAll(nodeIds)
                    if (missingNodeIds.isNotEmpty()) {
                        throw NotFoundException("Nodes with ids [${missingNodeIds.joinToString()}] not found")
                    }

                    val allNodeIds = nodeRepository.getAll().map(NodeEntity::id)

                    val remainingNodeIds = allNodeIds - nodeIds.toSet()
                    remainingNodeIds.forEach { nodeId ->
                        userIds.forEach { userId ->
                            userNodesRepository.deleteByUserAndNode(userId = userId, nodeId = nodeId)
                            subscriptionsRepository.deleteByUserAndNode(userId = userId, nodeId = nodeId)
                        }
                    }

                    val userNodes = userNodesRepository.getAll()
                    val subscriptions = subscriptionsRepository.getAll()

                    val userNodesToInsert = mutableListOf<InsertUserNodeEntity>()
                    val subscriptionsToInsert = mutableListOf<InsertSubscriptionEntity>()

                    userIds.forEach { userId ->
                        nodeIds.forEach { nodeId ->
                            if (userNodes.find { it.userId == userId && it.nodeId == nodeId } == null) {
                                userNodesToInsert += InsertUserNodeEntity(
                                    userId = userId,
                                    nodeId = nodeId
                                )
                            }

                            if (subscriptions.find { it.userId == userId && it.nodeId == nodeId } == null) {
                                subscriptionsToInsert += InsertSubscriptionEntity(
                                    userId = userId,
                                    nodeId = nodeId
                                )
                            }
                        }
                    }

                    userNodesRepository.insertAll(userNodesToInsert)
                    subscriptionsRepository.insertAll(subscriptionsToInsert)

                    nodeDeployManager.deployNodesAsync(nodeIds)

                    respondSuccess {
                        UsersAttachDetachResponse(
                            userIds = userIds.map(UUID::toString),
                            nodeIds = nodeIds.map(UUID::toString)
                        )
                    }
                }

                put {
                    val body = call.receive<UsersNodesDto>()

                    val userIds = body.userIds.map(String::toUUID).ifEmpty {
                        throw BadRequestException("userIds must not be empty")
                    }

                    val nodeIds = body.nodeIds.map(String::toUUID).ifEmpty {
                        throw BadRequestException("nodeIds must not be empty")
                    }

                    val missingUserIds = userRepository.existsAll(userIds)
                    if (missingUserIds.isNotEmpty()) {
                        throw NotFoundException("Users with ids [${missingUserIds.joinToString()}] not found")
                    }

                    val missingNodeIds = nodeRepository.existsAll(nodeIds)
                    if (missingNodeIds.isNotEmpty()) {
                        throw NotFoundException("Nodes with ids [${missingNodeIds.joinToString()}] not found")
                    }

                    val currentUserNodes = userNodesRepository.getAllByUsers(userIds)
                    val currentSubscriptions = subscriptionsRepository.getAllByUsers(userIds)

                    val userNodesToInsert = mutableListOf<InsertUserNodeEntity>()
                    val subscriptionsToInsert = mutableListOf<InsertSubscriptionEntity>()

                    userIds.forEach { userId ->
                        nodeIds.forEach { nodeId ->
                            val userNode = currentUserNodes.find {
                                it.userId == userId && it.nodeId == nodeId
                            }

                            if (userNode == null) {
                                userNodesToInsert += InsertUserNodeEntity(
                                    userId = userId,
                                    nodeId = nodeId
                                )
                            }

                            val subscription = currentSubscriptions.find {
                                it.userId == userId && it.nodeId == nodeId
                            }

                            if (subscription == null) {
                                subscriptionsToInsert += InsertSubscriptionEntity(
                                    userId = userId,
                                    nodeId = nodeId
                                )
                            }
                        }
                    }

                    userNodesRepository.insertAll(userNodesToInsert)
                    subscriptionsRepository.insertAll(subscriptionsToInsert)

                    nodeDeployManager.deployNodesAsync(nodeIds)

                    respondSuccess {
                        UsersAttachDetachResponse(
                            userIds = userIds.map(UUID::toString),
                            nodeIds = nodeIds.map(UUID::toString)
                        )
                    }
                }

                delete {
                    val body = call.receive<UsersNodesDto>()

                    val userIds = body.userIds.map(String::toUUID).ifEmpty {
                        throw BadRequestException("userIds must not be empty")
                    }

                    val nodeIds = body.nodeIds.map(String::toUUID).ifEmpty {
                        throw BadRequestException("nodeIds must not be empty")
                    }

                    val missingUserIds = userRepository.existsAll(userIds)
                    if (missingUserIds.isNotEmpty()) {
                        throw NotFoundException("Users with ids [${missingUserIds.joinToString()}] not found")
                    }

                    val missingNodeIds = nodeRepository.existsAll(nodeIds)
                    if (missingNodeIds.isNotEmpty()) {
                        throw NotFoundException("Nodes with ids [${missingNodeIds.joinToString()}] not found")
                    }

                    userNodesRepository.deleteAllByUsersNodes(userIds, nodeIds)
                    subscriptionsRepository.deleteAllByUsersNodes(userIds, nodeIds)

                    nodeDeployManager.deployNodesAsync(nodeIds)

                    respondSuccess {
                        UsersAttachDetachResponse(
                            userIds = userIds.map(UUID::toString),
                            nodeIds = nodeIds.map(UUID::toString)
                        )
                    }
                }
            }
        }

        post("register") {
            val body = call.receive<RegisterUserDto>()

            val inviteSha256 = body.inviteToken.sha256()
            val currentInvite = inviteRepository.getBySha256(inviteSha256)
            val currentUser = userRepository.getByTelegramId(body.tgId)

            when {
                currentInvite == null -> {
                    throw NotFoundException("Invite token not found")
                }

                currentUser != null -> {
                    respondSuccess { UserCreatedResponse(userId = currentUser.id.toString()) }
                }

                currentInvite.usedAt != null -> {
                    inviteRepository.update(
                        id = currentInvite.id,
                        entity = UpdateInviteEntity(attempts = currentInvite.attempts + 1)
                    )
                    respondError(HttpStatusCode.Conflict) { "Invite already claimed" }
                }

                currentInvite.expiredAt <= Clock.System.now() -> {
                    inviteRepository.update(
                        id = currentInvite.id,
                        entity = UpdateInviteEntity(attempts = currentInvite.attempts + 1)
                    )
                    respondError(HttpStatusCode.Gone) { "Invite is expired" }
                }

                else -> {
                    val newUser = InsertUserEntity(
                        telegramId = body.tgId,
                        expiredAt = currentInvite.configDurationDays?.let { days ->
                            Clock.System.now().plus(days.days)
                        }?.toString(),
                        totalTraffic = currentInvite.totalTraffic,
                        title = currentInvite.title
                    )
                    val newUserId = userRepository.insert(newUser)
                    val nodeIds = nodeRepository.getByInviteId(currentInvite.id).map(NodeEntity::id)

                    newSuspendedTransaction {
                        SubscriptionsTable.batchInsert(nodeIds) { nodeId ->
                            this[SubscriptionsTable.userId] = newUserId
                            this[SubscriptionsTable.nodeId] = nodeId
                        }
                        UserNodesTable.batchInsert(nodeIds) { nodeId ->
                            this[UserNodesTable.userId] = newUserId
                            this[UserNodesTable.nodeId] = nodeId
                            this[UserNodesTable.uuid] = UUID.randomUUID()
                            this[UserNodesTable.email] = "${newUserId}@$nodeId"
                        }
                    }

                    inviteRepository.update(
                        id = currentInvite.id,
                        entity = UpdateInviteEntity(
                            used = true,
                            attempts = currentInvite.attempts + 1
                        )
                    )

                    nodeDeployManager.deployNodesAsync(nodeIds)

                    respondSuccess(HttpStatusCode.Created) {
                        UserCreatedResponse(newUserId.toString())
                    }
                }
            }
        }

        route("{id}") {
            get {
                val id = call.parameters.getOrFail("id").toUUID()
                val current = userRepository.getById(id)?.mapToDomain()?.mapToDto()
                respondSuccess { current }
            }
            delete {
                val id = call.parameters.getOrFail("id").toUUID()
                val isSuccess = userRepository.delete(id)
                respondSuccess { isSuccess }
            }
            patch {
                val id = call.parameters.getOrFail("id").toUUID()
                val body = call.receive<UpdateUserDto>()
                val isSuccess = userRepository.update(id, body.mapToEntity())

                if (isSuccess && (body.expiredAt.exists()) || body.totalTraffic.exists()) {
                    userStatusManager.syncUserStatusAsync()
                }

                respondSuccess { isSuccess }
            }

            post("status") {
                val id = call.parameters.getOrFail("id").toUUID()
                val body = call.receive<UserUpdateStatusDto>()
                val isSuccess = userRepository.update(id, body.mapToEntity())
                respondSuccess { isSuccess }

                if (isSuccess) {
                    userStatusManager.syncUserStatusAsync()
                }
            }

            post("expiredAt") {
                val id = call.parameters.getOrFail("id").toUUID()
                val body = call.receive<UserUpdateExpiredAtDto>()
                val isSuccess = userRepository.update(id, body.mapToEntity())
                respondSuccess { isSuccess }

                if (isSuccess) {
                    userStatusManager.syncUserStatusAsync()
                }
            }

            route("nodes") {
                post {
                    val userId = call.parameters.getOrFail("id").toUUID()
                    val body = call.receive<UserAttachToNodesDto>()
                    val nodeIds = body.nodeIds.map(String::toUUID)

                    if (nodeIds.isEmpty()) throw BadRequestException("nodeIds must not be empty")

                    userRepository.getById(userId) ?: throw NotFoundException("User with id $userId not found")
                    nodeIds.forEach { nodeId ->
                        nodeRepository.getById(nodeId) ?: throw NotFoundException("Node with id $nodeId not found")
                    }

                    val allNodeIds = nodeRepository.getAll().map(NodeEntity::id)

                    val remainingNodeIds = allNodeIds - nodeIds.toSet()
                    remainingNodeIds.forEach { nodeId ->
                        userNodesRepository.deleteByUserAndNode(userId = userId, nodeId = nodeId)
                        subscriptionsRepository.deleteByUserAndNode(userId = userId, nodeId = nodeId)
                    }

                    val userNodes = userNodesRepository.getAllByUser(userId)
                    val subscriptions = subscriptionsRepository.getAllByUser(userId)

                    nodeIds.forEach { nodeId ->
                        if (userNodes.find { it.userId == userId && it.nodeId == nodeId } == null) {
                            userNodesRepository.insert(
                                InsertUserNodeEntity(
                                    userId = userId,
                                    nodeId = nodeId
                                )
                            )
                        }

                        if (subscriptions.find { it.userId == userId && it.nodeId == nodeId } == null) {
                            subscriptionsRepository.insert(
                                InsertSubscriptionEntity(
                                    userId = userId,
                                    nodeId = nodeId
                                )
                            )
                        }
                    }

                    nodeDeployManager.deployNodesAsync(nodeIds)

                    respondSuccess {
                        UserAttachDetachResponse(
                            userId = userId.toString(),
                            nodeIds = nodeIds.map(UUID::toString)
                        )
                    }
                }

                put {
                    val userId = call.parameters.getOrFail("id").toUUID()
                    val body = call.receive<UserAttachToNodesDto>()
                    val nodeIds = body.nodeIds.map(String::toUUID)

                    userRepository.getById(userId) ?: throw NotFoundException("User with id $userId not found")
                    nodeIds.forEach { nodeId ->
                        nodeRepository.getById(nodeId) ?: throw NotFoundException("Node with id $nodeId not found")
                    }

                    nodeIds.forEach { nodeId ->
                        val userNodeEntry =
                            userNodesRepository.getByUserAndNode(userId = userId, nodeId = nodeId)
                        val subscriptionEntry =
                            subscriptionsRepository.getByUserAndNode(userId = userId, nodeId = nodeId)

                        if (userNodeEntry == null) {
                            userNodesRepository.insert(
                                InsertUserNodeEntity(
                                    userId = userId,
                                    nodeId = nodeId
                                )
                            )
                        }

                        if (subscriptionEntry == null) {
                            subscriptionsRepository.insert(
                                InsertSubscriptionEntity(
                                    userId = userId,
                                    nodeId = nodeId
                                )
                            )
                        }
                    }

                    nodeDeployManager.deployNodesAsync(nodeIds)

                    respondSuccess {
                        UserAttachDetachResponse(
                            userId = userId.toString(),
                            nodeIds = nodeIds.map(UUID::toString)
                        )
                    }
                }

                delete {
                    val userId = call.parameters.getOrFail("id").toUUID()
                    val body = call.receive<UserDetachFromNodesDto>()
                    val nodeIds = body.nodeIds.map(String::toUUID)

                    userRepository.getById(userId) ?: throw NotFoundException("User with id $userId not found")
                    nodeIds.forEach { nodeId ->
                        nodeRepository.getById(nodeId) ?: throw NotFoundException("Node with id $nodeId not found")
                    }

                    nodeIds.forEach { nodeId ->
                        val userNodeEntry =
                            userNodesRepository.getByUserAndNode(userId = userId, nodeId = nodeId)
                        val subscriptionEntry =
                            subscriptionsRepository.getByUserAndNode(userId = userId, nodeId = nodeId)

                        if (userNodeEntry != null) {
                            userNodesRepository.deleteByUserAndNode(userId = userId, nodeId = nodeId)
                        }

                        if (subscriptionEntry != null) {
                            subscriptionsRepository.deleteByUserAndNode(userId = userId, nodeId = nodeId)
                        }
                    }

                    nodeDeployManager.deployNodesAsync(nodeIds)

                    respondSuccess {
                        UserAttachDetachResponse(
                            userId = userId.toString(),
                            nodeIds = nodeIds.map(UUID::toString)
                        )
                    }
                }
            }

            route("node/{nodeId}") {
                put {
                    val userId = call.parameters.getOrFail("id").toUUID()
                    val nodeId = call.parameters.getOrFail("nodeId").toUUID()

                    userRepository.getById(userId) ?: throw NotFoundException("User with id $userId not found")
                    nodeRepository.getById(nodeId) ?: throw NotFoundException("Node with id $nodeId not found")

                    val userNodeEntry = userNodesRepository.getByUserAndNode(userId = userId, nodeId = nodeId)
                    val subscriptionEntry = subscriptionsRepository.getByUserAndNode(userId = userId, nodeId = nodeId)

                    if (userNodeEntry != null && subscriptionEntry != null) {
                        respondSuccess {
                            UserAttachDetachResponse(
                                userId = userId.toString(),
                                nodeIds = listOf(nodeId.toString())
                            )
                        }
                        return@put
                    }

                    if (userNodeEntry == null) {
                        userNodesRepository.insert(
                            InsertUserNodeEntity(
                                userId = userId,
                                nodeId = nodeId
                            )
                        )
                    }

                    if (subscriptionEntry == null) {
                        subscriptionsRepository.insert(
                            InsertSubscriptionEntity(
                                userId = userId,
                                nodeId = nodeId
                            )
                        )
                    }

                    nodeDeployManager.deployNodesAsync(listOf(nodeId))

                    respondSuccess {
                        UserAttachDetachResponse(
                            userId = userId.toString(),
                            nodeIds = listOf(nodeId.toString())
                        )
                    }
                }

                delete {
                    val userId = call.parameters.getOrFail("id").toUUID()
                    val nodeId = call.parameters.getOrFail("nodeId").toUUID()

                    userRepository.getById(userId) ?: throw NotFoundException("User with id $userId not found")
                    nodeRepository.getById(nodeId) ?: throw NotFoundException("Node with id $nodeId not found")

                    val userNodeEntry = userNodesRepository.getByUserAndNode(userId = userId, nodeId = nodeId)
                    val subscriptionEntry = subscriptionsRepository.getByUserAndNode(userId = userId, nodeId = nodeId)

                    if (userNodeEntry == null && subscriptionEntry == null) {
                        respondSuccess {
                            UserAttachDetachResponse(
                                userId = userId.toString(),
                                nodeIds = listOf(nodeId.toString())
                            )
                        }
                        return@delete
                    }

                    if (userNodeEntry != null) {
                        userNodesRepository.deleteByUserAndNode(userId = userId, nodeId = nodeId)
                    }

                    if (subscriptionEntry != null) {
                        subscriptionsRepository.deleteByUserAndNode(userId = userId, nodeId = nodeId)
                    }

                    nodeDeployManager.deployNodesAsync(listOf(nodeId))

                    respondSuccess {
                        UserAttachDetachResponse(
                            userId = userId.toString(),
                            nodeIds = listOf(nodeId.toString())
                        )
                    }
                }
            }
        }
    }
}
