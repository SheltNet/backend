package dev.meloda.shelt.common

import dev.meloda.shelt.common.Field.Missing.asField
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.logger
import dev.meloda.shelt.model.NodeStatus
import dev.meloda.shelt.model.NodeStatusDto
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.model.entity.UpdateNodeEntity
import dev.meloda.shelt.repository.NodeRepository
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

class NodeStatusManager(
    private val nodeRepository: NodeRepository,
    private val httpClient: HttpClient,
) : CoroutineScope {

    private val exceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            logger.errorTag(TAG, throwable.stackTraceToString())
        }

    override val coroutineContext = Dispatchers.IO + exceptionHandler

    fun init() {
        if (!Environment.enableNodeStatusManager) {
            logger.debugTag(TAG, "NODE STATUS MANAGER WAS NOT ENABLED")
            return
        }

        logger.debugTag(TAG, "STARTED")

        val executor = Executors.newSingleThreadScheduledExecutor()

        executor.scheduleAtFixedRate(
            { launch { fetchAndSaveStatuses() } },
            0,
            TimeUnit.MINUTES.toMillis(1),
            TimeUnit.MILLISECONDS
        )
    }

    suspend fun fetchAndSaveStatuses() {
        val nodes = nodeRepository.getAllNotDisabled().map(NodeEntity::mapToDomain)

        nodes.forEach { node ->
            val response = try {
                httpClient.get("${node.apiUrl}/status") {
                    header(HttpHeaders.Authorization, "Bearer ${Environment.nodeBearer}")
                    contentType(ContentType.Application.Json)
                }.body<NodeStatusDto>()
            } catch (e: Exception) {
                logger.errorTag(
                    TAG,
                    "Error fetching status for node with id '{}': \n{}",
                    node.id,
                    e.stackTraceToString()
                )
                null
            }

            logger.debugTag(TAG, "STATUS FOR NODE {}\n{}", node.id, response)

            if (response != null) {
                val newStatus = if (response.xrayUp) NodeStatus.ACTIVE else NodeStatus.ERROR
                if (node.status != newStatus) {
                    nodeRepository.update(
                        id = node.id,
                        entity = UpdateNodeEntity(status = newStatus.asField())
                    )
                }
            } else {
                val newStatus = NodeStatus.UNKNOWN
                if (node.status != newStatus) {
                    nodeRepository.update(
                        id = node.id,
                        entity = UpdateNodeEntity(status = newStatus.asField())
                    )
                }
            }
        }
    }

    companion object {
        private const val TAG = "NODE STATUS MANAGER"
    }
}
