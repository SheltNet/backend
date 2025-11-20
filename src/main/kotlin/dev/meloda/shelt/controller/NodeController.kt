package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.*
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.logger
import dev.meloda.shelt.model.DeployAllResponse
import dev.meloda.shelt.model.DeployNodeResult
import dev.meloda.shelt.model.FailedDeployResult
import dev.meloda.shelt.model.domain.Node
import dev.meloda.shelt.model.dto.*
import dev.meloda.shelt.model.dto.node.CreateNodeDto
import dev.meloda.shelt.model.dto.node.UpdateNodeDto
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.repository.NodeRepository
import dev.meloda.shelt.validator.NodeValidator
import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.util.*
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import java.util.*

class NodeController(
    validator: NodeValidator,
    private val nodeRepository: NodeRepository,
    private val nodeDeployManager: NodeDeployManager,
    private val httpClient: HttpClient,
) : Controller {

    override val basePath: String = "/nodes"
    override var validation: RouteValidation? = validator.setup()

    override fun Route.applyRoutes() {
        installValidation()

        get {
            val userId = call.request.queryParameters["userId"]?.toUUID()

            val nodes = if (userId == null) {
                nodeRepository.getAll()
            } else {
                nodeRepository.getByUserId(userId)
            }
                .asSequence()
                .map(NodeEntity::mapToDomain)
                .map(Node::mapToDto)
                .toList()

            respondSuccess { nodes }
        }

        post {
            val body = call.receive<CreateNodeDto>()
            val id = nodeRepository.insert(body.mapToEntity()).toString()
            respondSuccess(HttpStatusCode.Created) { id }
        }

        route("{id}") {
            get {
                val nodeId = call.parameters.getOrFail("id").toUUID()
                val currentNode = nodeRepository.getById(nodeId)?.mapToDomain()?.mapToDto()
                if (currentNode == null) {
                    respondError(HttpStatusCode.NotFound) { "Node with id $nodeId not found" }
                } else {
                    respondSuccess { currentNode }
                }
            }

            post("deploy") {
                val nodeId = call.parameters.getOrFail("id").toUUID()
                val result = nodeDeployManager.deployNode(nodeId)

                result.error?.let { respondError(HttpStatusCode.BadRequest) { it } }
                result.applyResult?.let { respondSuccess { it } }
            }

            patch {
                val id = call.parameters.getOrFail("id").toUUID()
                nodeRepository.getById(id) ?: throw NotFoundException("Node with id $id not found")
                val body = call.receive<UpdateNodeDto>()
                val isSuccess = nodeRepository.update(id, body.mapToEntity())
                respondSuccess { isSuccess }
            }

            delete {
                val id = call.parameters.getOrFail("id").toUUID()
                val isSuccess = nodeRepository.delete(id)
                respondSuccess { isSuccess }
            }

            post("control") {
                val id = call.parameters.getOrFail("id").toUUID()
                val currentNode =
                    nodeRepository.getById(id)?.mapToDomain() ?: throw NotFoundException("Node with id $id not found")

                val body = call.receive<NodeControlOperationDto>()
                val operation = body.operation.let(NodeControlOperation::valueOf)

                val response = try {
                    httpClient.post("${currentNode.apiUrl}/control") {
                        timeout { requestTimeoutMillis = Environment.nodeDeployTimeout }
                        header(HttpHeaders.Authorization, "Bearer ${Environment.nodeBearer}")
                        url { parameters.append("op", operation.name) }
                    }
                } catch (e: Exception) {
                    logger.errorTag("NodeController", e.stackTraceToString())
                    null
                }

                if (response == null) {
                    call.respond(HttpStatusCode.InternalServerError)
                    return@post
                }

                val text = response.bodyAsText()
                if (response.status.value !in 200..299) {
                    call.respond(HttpStatusCode(response.status.value, text))
                    return@post
                } else {
                    val response: Map<String, Boolean> = Json.decodeFromString(text)
                    call.respond(
                        NodeControlOperationResponse(
                            nodeId = id.toString(),
                            operation = operation.name,
                            success = response["ok"] == true
                        )
                    )
                }
            }
        }

        route("batch") {
            post {
                val bodies = call.receive<List<CreateNodeDto>>()
                val ids = nodeRepository.insertAll(bodies.map(CreateNodeDto::mapToEntity)).map(UUID::toString)
                respondSuccess(HttpStatusCode.Created) { ids }
            }
            post("deploy") {
                coroutineScope {
                    val userId = call.request.queryParameters["userId"]?.toUUID()

                    val jobResults = if (userId == null) {
                        nodeDeployManager.deployAllNodes()
                    } else {
                        val nodeIds = nodeRepository.getByUserId(userId).map(NodeEntity::id)
                        nodeDeployManager.deployNodes(nodeIds)
                    }

                    val failedJobs = jobResults
                        .filter { it.error != null }
                        .map {
                            FailedDeployResult(
                                nodeId = it.nodeId.toString(),
                                error = it.error.orEmpty()
                            )
                        }

                    val successJobs = jobResults
                        .filter { it.applyResult != null }
                        .map {
                            DeployNodeResult(
                                nodeId = it.nodeId.toString(),
                                result = it.applyResult!!
                            )
                        }

                    call.respond(DeployAllResponse(failed = failedJobs, success = successJobs))
                }
            }
        }
    }
}
