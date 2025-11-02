package dev.meloda.shelt.common

import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.logger
import dev.meloda.shelt.model.*
import dev.meloda.shelt.model.dto.event.EventDto
import dev.meloda.shelt.repository.UserRepository
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import java.util.*
import kotlin.time.Duration.Companion.seconds

class EventManager(
    private val json: Json,
    private val userRepository: UserRepository,
) : CoroutineScope {

    private val exceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            logger.errorTag(TAG, throwable.stackTraceToString())
        }

    override val coroutineContext = Dispatchers.IO + exceptionHandler

    private var session: WebSocketSession? = null
    private var isEnabled: Boolean = false

    fun init(session: WebSocketSession) {
        isEnabled = Environment.enableEvents
        if (!isEnabled) {
            logger.debugTag(TAG, "EVENTS WAS NOT ENABLED")
            return
        }

        logger.debugTag(TAG, "INIT")
        this.session = session
    }

    fun start() {
        if (!isEnabled) {
            return
        }

        logger.debugTag(TAG, "START")
    }

    fun stop() {
        if (!isEnabled) {
            return
        }

        logger.debugTag(TAG, "STOP")
        session = null
    }

    suspend fun handleEvent(event: Event) {
        logger.debugTag(TAG, "handleEvent: $event")

        when (event) {
            is Event.Test -> {
                val telegramUserIds = userRepository.getTelegramIds(event.userIds)
                val message = event.message ?: "Test event"

                for (userId in telegramUserIds) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.TEST,
                        event = BotEvent.Test(
                            userId = userId,
                            message = message
                        )
                    )

                    sendEvent(socketEvent)
                }
            }

            is Event.Expiration -> {
                val payingUsers = if (event.userIds.isNullOrEmpty()) {
                    userRepository.getAllActivePayingNotifying()
                } else {
                    userRepository.getAllByIds(event.userIds)
                }

                payingUsers.forEach { user ->
                    require(user.expiredAt != null && user.notifyDays != null)

                    val now = Clock.System.now()
                    if (user.expiredAt < now) {
                        val socketEvent = SocketEvent(
                            id = UUID.randomUUID().toString(),
                            kind = EventKind.EXPIRATION,
                            event = BotEvent.Expiration(user.telegramId, -1)
                        )

                        sendEvent(socketEvent)
                    } else {
                        val daysBeforeExpiration =
                            now.daysUntil(user.expiredAt, timeZone = TimeZone.currentSystemDefault())
                        val notifyDays = user.notifyDays.split(",").map(String::toInt)
                        if (daysBeforeExpiration in notifyDays) {
                            val socketEvent = SocketEvent(
                                id = UUID.randomUUID().toString(),
                                kind = EventKind.EXPIRATION,
                                event = BotEvent.Expiration(user.telegramId, daysBeforeExpiration)
                            )

                            sendEvent(socketEvent)
                        }
                    }
                }
            }

            is Event.Exhaustion -> {
                val users = userRepository.getAllByIds(event.userIds)
                users.forEach { user ->
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.EXHAUSTION,
                        event = BotEvent.Exhaustion(user.telegramId)
                    )

                    sendEvent(socketEvent)
                }
            }

            is Event.PaymentChange -> {
                val userTelegramIds = userRepository.getPayingTelegramIds()
                for (userId in userTelegramIds) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.PAYMENT_CHANGE,
                        event = BotEvent.PaymentChange(
                            userId,
                            event.message
                                ?: "❗Внимание❗\n\nБыли изменены реквизиты оплаты.\nПожалуйста, ознакомьтесь с новыми реквизитами."
                        )
                    )

                    sendEvent(socketEvent)
                }
            }

            is Event.Technical -> {
                val userIds = userRepository.getAllTelegramIds()
                for (userId in userIds) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.TECHNICAL,
                        event = BotEvent.Technical(
                            userId = userId,
                            message = event.message
                        )
                    )

                    sendEvent(socketEvent)
                }
            }

            is Event.Warning -> {
                val userTelegramIds = userRepository.getTelegramIds(event.userIds)
                for (userId in userTelegramIds) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.WARNING,
                        event = BotEvent.Warning(
                            userId = userId,
                            message = event.message
                        )
                    )

                    sendEvent(socketEvent)
                }
            }

            is Event.Feature -> {
                val userTelegramIds = userRepository.getAllTelegramIds()
                for (userId in userTelegramIds) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.FEATURE,
                        event = BotEvent.Feature(
                            userId = userId,
                            message = event.message
                        )
                    )

                    sendEvent(socketEvent)
                }
            }
        }
    }

    fun handle(dto: EventDto) {
        launch {
            logger.debugTag(TAG, "HANDLE: $dto")

            val event: Event = when (EventKind.valueOf(dto.kind)) {
                EventKind.TEST -> {
                    val body: EventBody.Test = json.decodeFromJsonElement(dto.body)
                    Event.Test(
                        userIds = body.userIds.map(String::toUUID),
                        message = body.message
                    )
                }

                EventKind.EXPIRATION -> {
                    val body: EventBody.Expiration = json.decodeFromJsonElement(dto.body)
                    Event.Expiration(
                        userIds = body.userIds?.map(String::toUUID),
                        message = body.message
                    )
                }

                EventKind.EXHAUSTION -> {
                    val body: EventBody.Exhaustion = json.decodeFromJsonElement(dto.body)
                    Event.Exhaustion(
                        userIds = body.userIds.map(String::toUUID)
                    )
                }

                EventKind.PAYMENT_CHANGE -> {
                    val body: EventBody.PaymentChange = json.decodeFromJsonElement(dto.body)
                    Event.PaymentChange(message = body.message)
                }

                EventKind.TECHNICAL -> {
                    val body: EventBody.Technical = json.decodeFromJsonElement(dto.body)
                    Event.Technical(message = body.message)
                }

                EventKind.WARNING -> {
                    val body: EventBody.Warning = json.decodeFromJsonElement(dto.body)
                    Event.Warning(userIds = body.userIds.map(String::toUUID), message = body.message)
                }

                EventKind.FEATURE -> {
                    val body: EventBody.Feature = json.decodeFromJsonElement(dto.body)
                    Event.Feature(message = body.message)
                }
            }

            handleEvent(event)
        }
    }

    private suspend inline fun <reified T : BotEvent> sendEvent(event: SocketEvent<T>, withDelay: Boolean = true) {
        val stringEvent = json.encodeToString(event)
        session?.send(stringEvent)
        if (withDelay) {
            delay(1.seconds)
        }
    }

    companion object {
        private const val TAG = "EVENT MANAGER"
    }
}
