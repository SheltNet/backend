package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.*
import dev.meloda.shelt.common.Field.Missing.asField
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.model.entity.SubscriptionEntity
import dev.meloda.shelt.model.entity.UpdateUserEntity
import dev.meloda.shelt.repository.NodeRepository
import dev.meloda.shelt.repository.SubscriptionsRepository
import dev.meloda.shelt.repository.UserNodesRepository
import dev.meloda.shelt.repository.UserRepository
import dev.meloda.shelt.utils.Utils
import dev.meloda.shelt.utils.Utils.toBase64
import dev.meloda.shelt.utils.daysPluralizer
import io.ktor.http.*
import io.ktor.server.plugins.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.util.*
import kotlinx.datetime.Clock
import java.net.URLEncoder
import java.util.*
import kotlin.math.abs

class SubscriptionController(
    private val userRepository: UserRepository,
    private val nodeRepository: NodeRepository,
    private val userNodesRepository: UserNodesRepository,
    private val subscriptionsRepository: SubscriptionsRepository,
) : Controller {

    override val basePath: String = "/sub"
    override val requiresAuth: Boolean = false

    override fun Route.applyRoutes() {
        get("{userId}") {
            val userId = call.parameters.getOrFail("userId").toUUID()
            val currentUser = userRepository.getById(userId)
                ?: throw NotFoundException("User with id $userId not found")

            val type = call.request.queryParameters["type"]
            val userAgent: String = call.request.headers["User-Agent"].orEmpty()

            val hwIdString: String? = (call.request.headers[SubscriptionsHeaders.X_HWID]
                ?: call.request.headers[SubscriptionsHeaders.X_HWID.uppercase()])?.trim().orEmpty().ifEmpty { null }

            if (hwIdString != null) {
                val userHwIds = currentUser.hwIds?.split(",")?.toSet() ?: emptySet()
                val newHwIds = userHwIds.toMutableSet().also { it.add(hwIdString) }.toSet()
                if (userHwIds != newHwIds) {
                    userRepository.update(
                        userId,
                        UpdateUserEntity(hwIds = newHwIds.joinToString(",").asField(currentUser.hwIds))
                    )
                }
            }

            // TODO: 23.02.2026, Danil Nikolaev: improve
            val subType = type?.takeIf { it in listOf("xray", "clash") } ?: run {
                val isHiddify = userAgent.lowercase().startsWith("hiddify")
                when {
                    isHiddify -> "xray"
                    userAgent.lowercase().contains("clash") -> "clash"
                    else -> "xray"
                }
            }

            if (currentUser.status in listOf(UserStatus.DISABLED, UserStatus.NOT_REGISTERED)) {
                respondError(HttpStatusCode.Forbidden) { "subscription_inactive" }
                return@get
            }

            val userNodeIds = subscriptionsRepository.getAllByUser(userId)
                .map(SubscriptionEntity::nodeId)

            val userNodes = userNodeIds.let { nodeRepository.getByIds(it) }

            val credentials = userNodesRepository.getByUserAndNodes(userId, userNodeIds)
            val headersMap = mutableMapOf<String, String>()

            Environment.profileTitle?.let { title ->
                headersMap += XrayHeaders.PROFILE_TITLE to kotlin.run {
                    "base64:" + Base64.getUrlEncoder().encodeToString(title.toByteArray(Charsets.UTF_8))
                }

                headersMap += "Content-Disposition" to
                        "attachment; filename=${URLEncoder.encode(title, Charsets.UTF_8)}"
            }
            Environment.profileUpdateInterval?.let { interval ->
                headersMap += XrayHeaders.PROFILE_UPDATE_INTERVAL to interval.toString()
            }

            headersMap += XrayHeaders.SUBSCRIPTION_USER_INFO to "" +
                    "upload=${currentUser.upload};" +
                    "download=${currentUser.download};" +
                    "total=${currentUser.totalTraffic ?: 0};" +
                    "expire=${currentUser.expiredAt?.epochSeconds ?: 0}"

            Environment.supportUrl?.let { url ->
                headersMap += XrayHeaders.SUPPORT_URL to url
            }

            val isFlClashX = userAgent.contains("FlClash X")
            if (isFlClashX) {
                Environment.profileTitle?.let { headersMap += FlClashXHeaders.SERVICE_NAME to it }
                headersMap += mapOf(
                    FlClashXHeaders.CUSTOM to "add",
                    FlClashXHeaders.WIDGETS to "announce,metainfo,networkDetection,intranetIp,changeServerButton,serviceInfo,networkSpeed,trafficUsage,memoryInfo",
                    FlClashXHeaders.VIEW to "type:tab; sort:delay; layout:loose; icon:standard; card:min"
                )
            }

            Environment.announcement?.let {
                headersMap += SubscriptionsHeaders.ANNOUNCE to it
            }

            val isHapp = userAgent.contains("Happ")
            if (isHapp) {
                headersMap += mapOf(
                    HappHeaders.NOTIFICATION_SUBS_EXPIRE to "1",
//                    HappHeaders.HIDE_SETTINGS to "1",
//                    HappHeaders.SUBSCRIPTION_AUTO_UPDATE_OPEN_ENABLE to "1",
                )

                Environment.happProviderId?.let {
                    headersMap += HappHeaders.PROVIDER_ID to it
                }

                Environment.happRoutingBase64?.let { routing ->
                    headersMap += HappHeaders.ROUTING to routing
                }

                if (currentUser.paying) {
                    val now = Clock.System.now()
                    val expire = currentUser.expiredAt
                    if (expire != null) {
                        val diff = expire - now
                        val days = diff.inWholeDays

                        headersMap += SubscriptionsHeaders.ANNOUNCE to "base64:" +
                                if (diff.isNegative()) {
                                    "Истекла ${abs(days)} ${daysPluralizer(days)} назад"
                                } else {
                                    "Истекает через $days ${daysPluralizer(days)}"
                                }.toBase64()
                    }
                }
            }

            headersMap.forEach { (key, value) ->
                call.response.headers.append(
                    name = key,
                    value = value
                )
            }

            when (subType) {
                "xray" -> {
                    val lines = userNodes
                        .sortedBy(NodeEntity::name)
                        .mapNotNull { node ->
                            val cred = credentials.firstOrNull { it.nodeId == node.id }
                            if (cred != null) {
                                Utils.renderVlessRealityUri(
                                    realityUuid = cred.uuid.toString(),
                                    node = node,
                                    isHapp = isHapp
                                )
                            } else null
                        }

                    val body = lines.joinToString("\n") +
                            if (isHapp && Environment.happProviderId != null) "\n#providerId ${Environment.happProviderId}" else ""
                    call.response.headers.append(HttpHeaders.CacheControl, "no-store")
                    call.respondText(body.toBase64(), ContentType.Text.Plain)
                }

                "clash" -> {
                    val yaml = Utils.clashSubscriptionYaml(
                        creds = credentials,
                        nodes = userNodes.sortedBy(NodeEntity::name)
                    )
                    call.response.headers.append(HttpHeaders.CacheControl, "no-store")
                    call.respondText(yaml, ContentType.parse("application/yaml"))
                }
            }
        }
    }
}
