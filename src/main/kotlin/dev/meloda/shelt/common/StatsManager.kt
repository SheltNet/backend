package dev.meloda.shelt.common

import dev.meloda.shelt.common.Field.Missing.asField
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.logger
import dev.meloda.shelt.model.NodeStatsDto
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.model.entity.UpdateNodeEntity
import dev.meloda.shelt.model.entity.UpdateUserEntity
import dev.meloda.shelt.repository.NodeRepository
import dev.meloda.shelt.repository.UserNodesRepository
import dev.meloda.shelt.repository.UserRepository
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class StatsManager(
    private val httpClient: HttpClient,
    private val nodeRepository: NodeRepository,
    private val userRepository: UserRepository,
    private val userNodesRepository: UserNodesRepository,
) : CoroutineScope {

    private val exceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            logger.errorTag(TAG, throwable.stackTraceToString())
        }

    override val coroutineContext = Dispatchers.IO + exceptionHandler

    fun init() {
        if (!Environment.enableStats) {
            logger.debugTag(TAG, "STATS WAS NOT ENABLED")
            return
        }

        logger.debugTag(TAG, "STARTED")

        val executor = Executors.newSingleThreadScheduledExecutor()

        executor.scheduleAtFixedRate(
            { launch { fetchAndSaveStats() } },
            0,
            // TODO: 29-Oct-25, Danil Nikolaev: extract to environment
            TimeUnit.MINUTES.toMillis(1),
            TimeUnit.MILLISECONDS
        )
    }

    suspend fun fetchAndSaveStats() {
        logger.debugTag(TAG, "JOB STARTED")

        val nodes = nodeRepository.getAll().map(NodeEntity::mapToDomain)

        nodes.forEach { node ->
            val response = try {
                httpClient.get("${node.apiUrl}/stats") {
                    header(HttpHeaders.Authorization, "Bearer ${Environment.nodeBearer}")
                    contentType(ContentType.Application.Json)
                    parameter("withReset", "true")
                }.body<NodeStatsDto>()

            } catch (e: Exception) {
                logger.errorTag(
                    TAG,
                    "Error fetching stats for node with id '{}': \n{}",
                    node.id,
                    e.stackTraceToString()
                )
                null
            }

            logger.debugTag(TAG, "STATS FOR NODE {}\n{}", node.id, response)

            if (response != null) {
                val inbound = response.inbound
                val newNodeDownload = node.download + inbound.downlink
                val newNodeUpload = node.upload + inbound.uplink

                logger.debugTag(
                    TAG,
                    "UPDATING STATS FOR NODE WITH ID '{}'\ndown: {}, up: {}",
                    node.id,
                    response.inbound.downlink,
                    response.inbound.uplink
                )
                nodeRepository.update(
                    node.id,
                    UpdateNodeEntity(
                        download = newNodeDownload.asField(node.download),
                        upload = newNodeUpload.asField(node.upload)
                    )
                )

                response.users.forEach { user ->
                    val (uuid, nodeId) = user.id.split("@").map(String::toUUID)
                    val userId = userNodesRepository.getByUUIDAndNode(uuid, nodeId)?.userId

                    if (userId == null) {
                        logger.errorTag(TAG, "USER NOT FOUND FOR UUID '{}' AND NODE_ID '{}'", uuid, nodeId)
                    } else {
                        val existingUser = userRepository.getById(userId)
                        if (existingUser != null) {
                            logger.debugTag(
                                TAG,
                                "UPDATING STATS FOR USER WITH TITLE '{}'\ndown: {}, up: {}",
                                user.id,
                                user.downlink,
                                user.uplink
                            )

                            val newDownload = existingUser.download + user.downlink
                            val newUpload = existingUser.upload + user.uplink

                            userRepository.update(
                                id = existingUser.id,
                                entity = UpdateUserEntity(download = newDownload.asField(), upload = newUpload.asField())
                            )
                        } else {
                            logger.debugTag(TAG, "USER WITH TITLE '{}' NOT FOUND. SKIPPING STATS UPDATE", user.id)
                        }
                    }
                }
            }
        }
    }

    companion object {
        private const val TAG = "STATS MANAGER"
    }
}
