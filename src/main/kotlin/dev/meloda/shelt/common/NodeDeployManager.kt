package dev.meloda.shelt.common

import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.database.UserNodesTable
import dev.meloda.shelt.logger
import dev.meloda.shelt.model.ApplyResult
import dev.meloda.shelt.model.Client
import dev.meloda.shelt.model.DeployResult
import dev.meloda.shelt.model.NodeRealityCfg
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.model.entity.UserEntity
import dev.meloda.shelt.repository.NodeRepository
import dev.meloda.shelt.repository.UserRepository
import dev.meloda.shelt.utils.Utils
import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.plugins.*
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class NodeDeployManager(
    private val nodeRepository: NodeRepository,
    private val userRepository: UserRepository,
    private val httpClient: HttpClient,
) : CoroutineScope {

    private val exceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            logger.errorTag(TAG, throwable.stackTraceToString())
        }

    override val coroutineContext = Dispatchers.IO + exceptionHandler

    fun init() {
        if (!Environment.enableAutoDeploy) {
            logger.debugTag(TAG, "AUTO DEPLOY WAS NOT ENABLED")
            return
        }

        logger.debugTag(TAG, "AUTO DEPLOY STARTED")

        deployAllAutoDeployableNodesAsync()
    }

    suspend fun deployAllNodes(): List<DeployResult> {
        val nodeIds = nodeRepository.getAll().map(NodeEntity::id)
        return deployNodes(nodeIds)
    }

    fun deployAllAutoDeployableNodesAsync() {
        launch {
            val nodeIds = nodeRepository.getAllAutoDeployable().map(NodeEntity::id)
            deployNodesAsync(nodeIds)
        }
    }

    suspend fun deployNodes(nodeIds: List<UUID>): List<DeployResult> {
        return nodeIds
            .map { async { deployNode(it) } }
            .awaitAll()
    }

    fun deployNodesAsync(nodeIds: List<UUID>) {
        nodeIds.forEach { nodeId -> launch { deployNode(nodeId) } }
    }

    suspend fun deployNode(nodeId: UUID): DeployResult {
        logger.debugTag(TAG, "DEPLOYING NODE: $nodeId")

        val currentNode =
            nodeRepository.getById(nodeId)?.mapToDomain() ?: throw NotFoundException("Node with id $nodeId not found")

        val activeUsers = userRepository.getAllActiveUsersForNode(nodeId)
        val activeUserIds = activeUsers.map(UserEntity::id)

        val clients = transaction {
            UserNodesTable
                .selectAll()
                .where { (UserNodesTable.nodeId eq nodeId) and (UserNodesTable.userId inList activeUserIds) }
                .map { row ->
                    val userId = row[UserNodesTable.uuid].toString()
                    val nodeId = row[UserNodesTable.nodeId].toString()
                    Client(id = userId, email = "$userId@$nodeId")
                }
        }

        val newConfig = Utils.renderRealityConfig(
            node = with(currentNode) {
                NodeRealityCfg(
                    port = currentNode.port,
                    dest = realityDest,
                    serverNames = realityServerNames.split(","),
                    privateKey = realityPrivateKey,
                    shortIds = realityShortIds.split(","),
                    flow = flow
                )
            },
            clients = clients
        )

        val bytes = newConfig.toByteArray(Charsets.UTF_8)

        val resp = try {
            httpClient.post("${currentNode.apiUrl}/config") {
                timeout { requestTimeoutMillis = Environment.nodeDeployTimeout }
                header(HttpHeaders.Authorization, "Bearer ${Environment.nodeBearer}")
                header("X-Config-SHA256", EncryptUtils.sha256Hex(bytes))
                contentType(ContentType.Application.Json)
                setBody(bytes)
            }
        } catch (e: Exception) {
            logger.errorTag(TAG, e.stackTraceToString())

            return DeployResult(
                nodeId = nodeId,
                applyResult = null,
                error = e.message
            )
        }

        val text = resp.bodyAsText()
        return if (resp.status.value !in 200..299) {
            DeployResult(
                nodeId = nodeId,
                applyResult = null,
                error = "agent error ${resp.status}: $text"
            )
        } else {
            val response = Json.decodeFromString(ApplyResult.serializer(), text)

            DeployResult(
                nodeId = nodeId,
                applyResult = response,
                error = null
            )
        }
    }

    companion object {
        private const val TAG = "NODE DEPLOY MANAGER"
    }
}
