package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.base.RouteValidation
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.database.InviteNodesTable
import dev.meloda.shelt.model.domain.Invite
import dev.meloda.shelt.model.entity.InsertInviteEntity
import dev.meloda.shelt.model.entity.InviteEntity
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.repository.InviteRepository
import dev.meloda.shelt.repository.NodeRepository
import dev.meloda.shelt.utils.Utils
import dev.meloda.shelt.utils.Utils.sha256
import dev.meloda.shelt.validator.InviteValidator
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.server.util.*
import kotlinx.datetime.Clock
import org.jetbrains.exposed.sql.batchInsert
import org.jetbrains.exposed.sql.transactions.transaction
import kotlin.time.Duration.Companion.days

class InviteController(
    validator: InviteValidator,
    private val inviteRepository: InviteRepository,
    private val nodeRepository: NodeRepository,
) : Controller {

    override val basePath: String = "/invites"
    override var validation: RouteValidation? = validator.setup()

    override fun Route.applyRoutes() {
        installValidation()

        get {
            val invites = inviteRepository.getAll()
                .asSequence()
                .map(InviteEntity::mapToDomain)
                .map(Invite::mapToDto)
                .toList()

            respondSuccess { invites }
        }
        get("unused") {
            val unusedInvites = inviteRepository.getAllUnused()
                .asSequence()
                .map(InviteEntity::mapToDomain)
                .map(Invite::mapToDto)
                .toList()

            respondSuccess { unusedInvites }
        }
        get("{invite}") {
            val inviteValue = call.parameters.getOrFail("invite")
            val invite = inviteRepository.getBySha256(inviteValue.sha256())?.mapToDomain()?.mapToDto()
            respondSuccess { invite }
        }
        post {
            val params = call.receiveNullable<Parameters>()
            val predefinedNodeIds = params?.get("nodeIds")?.split(",")?.map { it.toUUID() }
            val totalTraffic = params?.get("totalTraffic")?.toLongOrNull()
            val durationDays = params?.get("durationDays")?.toIntOrNull()
            val title = params?.get("title")?.trim()?.ifEmpty { null }

            val generatedInvite = Utils.generateInvite()

            val inviteId = inviteRepository.insert(
                InsertInviteEntity(
                    tokenSha256 = generatedInvite.sha256(),
                    expiredAt = Clock.System.now().plus(2.days),
                    totalTraffic = totalTraffic,
                    configDurationDays = durationDays,
                    title = title
                )
            )

            val nodeIds = predefinedNodeIds ?: nodeRepository.getAll().map(NodeEntity::id)

            transaction {
                InviteNodesTable.batchInsert(nodeIds) { nodeId ->
                    this[InviteNodesTable.inviteId] = inviteId
                    this[InviteNodesTable.nodeId] = nodeId
                }
            }

            val tgDeeplink = "https://t.me/${Environment.mainBotUsername}?start=$generatedInvite"
            respondSuccess { tgDeeplink }
        }
        delete("{id}") {
            val id = call.parameters.getOrFail("id").toUUID()
            val isSuccess = inviteRepository.delete(id)
            respondSuccess { isSuccess }
        }
    }
}
