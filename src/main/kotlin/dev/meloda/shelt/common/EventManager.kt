package dev.meloda.shelt.common

import dev.meloda.shelt.model.Event
import dev.meloda.shelt.model.EventKind
import dev.meloda.shelt.model.SocketEvent
import dev.meloda.shelt.service.UserService
import io.ktor.server.application.Application
import io.ktor.server.application.log
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.serialization.json.Json
import org.slf4j.Logger
import java.time.YearMonth
import java.util.*
import kotlin.time.Duration.Companion.seconds

class EventManager(
    private val json: Json,
    private val userService: UserService
) : CoroutineScope {

    private val exceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            println("EventManager: Error: ${throwable.stackTraceToString()}")
        }

    override val coroutineContext = Dispatchers.IO + exceptionHandler

    private var job: Job? = null
    private val eventSharedFlow = MutableSharedFlow<String>()

    private var _session: WebSocketSession? = null
    private val session: WebSocketSession get() = requireNotNull(_session)

    private var logger: Logger? = null

    fun init(application: Application, session: WebSocketSession) {
        this@EventManager._session = session
        this.logger = application.log
        logger?.debug("[EventManager]: init")
    }

    fun start() {
        logger?.debug("[EventManager]: start")
        job = launch {
            eventSharedFlow.collect(::handle)
        }
    }

    fun stop() {
        logger?.debug("[EventManager]: stop")
        job?.cancel()
        job = null
    }

    suspend fun handle(body: String) {
        logger?.debug("[EventManager]: handle: $body")
        val kind = body.split(" ").firstOrNull()?.let(EventKind::parseOrNull) ?: return

        when (kind) {
            EventKind.Test -> {
                val message = body
                    .split(" ")
                    .let {
                        if (it.size > 1) {
                            val builder = StringBuilder()
                            it.subList(1, it.size).forEach { string ->
                                builder.append(string)
                                builder.append(" ")
                            }
                            builder.toString().trim()
                        } else {
                            "Wow damn that was a test message. Cool."
                        }
                    }

                val affectedUserIds = listOf(100001, 100002)

                for (userId in affectedUserIds) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.Test.value,
                        event = Event.Test(
                            userId = userId,
                            message = message
                        )
                    )

                    send(json.encodeToString(socketEvent))
                    delay(1.seconds)
                }
            }

            EventKind.Payment -> {
                val dayToPay = body.split(" ")[1].toIntOrNull() ?: -1

                val calendar = Calendar.getInstance()
                val daysInCurrentMonth = YearMonth.of(
                    calendar[Calendar.YEAR],
                    calendar[Calendar.MONTH] + 1
                ).lengthOfMonth()

                val currentDay = calendar[Calendar.DAY_OF_MONTH]
                val diffDays = if (currentDay > dayToPay) {
                    daysInCurrentMonth - currentDay + dayToPay
                } else {
                    dayToPay - currentDay
                }

                val affectedUsers = userService.getAllByPaymentDay(dayToPay)
                    .asSequence()
                    .filter { !it.notifyDays.isNullOrEmpty() }
                    .filter {
                        val notifyDaysString = it.notifyDays.orEmpty()
                        val notifyDays = if (notifyDaysString.contains(",")) {
                            notifyDaysString.split(",").mapNotNull(String::toIntOrNull)
                        } else {
                            listOf(notifyDaysString.toIntOrNull() ?: -1)
                        }

                        notifyDays.contains(diffDays)
                    }
                    .toList()

                for (user in affectedUsers) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.Payment.value,
                        event = Event.Payment(user.telegramId, diffDays)
                    )

                    send(json.encodeToString(socketEvent))
                    delay(1.seconds)
                }
            }

            EventKind.PaymentChange -> {
                val affectedUsers = userService.getAll()
                    .filter { it.paymentDay > 0 }
                    .toList()

                for (user in affectedUsers) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.PaymentChange.value,
                        event = Event.PaymentChange(
                            user.telegramId,
                            "❗Внимание❗\n\nБыли изменены реквизиты оплаты.\nПожалуйста, ознакомьтесь с новыми реквизитами."
                        )
                    )

                    send(json.encodeToString(socketEvent))
                    delay(1.seconds)
                }
            }

            EventKind.Technical -> {
                val message = body
                    .split(" ")
                    .let {
                        val builder = StringBuilder()
                        it.subList(1, it.size).forEach { string ->
                            builder.append(string)
                            builder.append(" ")
                        }
                        builder.toString().trim()
                    }
                val affectedUsers = userService.getAll()

                for (user in affectedUsers) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.Technical.value,
                        event = Event.Technical(
                            userId = user.telegramId,
                            message = message
                        )
                    )

                    send(json.encodeToString(socketEvent))
                    delay(1.seconds)
                }
            }

            EventKind.Warning -> {
                val userId = body.split(" ")[1].toLongOrNull() ?: return
                val message = body
                    .split(" ")
                    .let {
                        val builder = StringBuilder()
                        it.subList(2, it.size).forEach { string ->
                            builder.append(string)
                            builder.append(" ")
                        }
                        builder.toString().trim()
                    }

                val socketEvent = SocketEvent(
                    id = UUID.randomUUID().toString(),
                    kind = EventKind.Warning.value,
                    event = Event.Warning(
                        userId = userId,
                        message = message
                    )
                )

                send(json.encodeToString(socketEvent))
                delay(1.seconds)
            }

            EventKind.Feature -> {
                val message = body
                    .split(" ")
                    .let {
                        val builder = StringBuilder()
                        it.subList(1, it.size).forEach { string ->
                            builder.append(string)
                            builder.append(" ")
                        }
                        builder.toString().trim()
                    }
                val affectedUsers = userService.getAll()

                for (user in affectedUsers) {
                    val socketEvent = SocketEvent(
                        id = UUID.randomUUID().toString(),
                        kind = EventKind.Feature.value,
                        event = Event.Feature(
                            userId = user.telegramId,
                            message = message
                        )
                    )

                    send(json.encodeToString(socketEvent))
                    delay(1.seconds)
                }
            }
        }
    }

    private suspend fun send(content: String) {
        session.send(content)
    }

    suspend fun emit(event: String) {
        logger?.debug("[EventManager]: emit: $event")
        eventSharedFlow.emit(event)
    }
}
