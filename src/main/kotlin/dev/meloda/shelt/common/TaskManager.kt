package dev.meloda.shelt.common

import dev.meloda.shelt.model.entity.UserEntity
import dev.meloda.shelt.service.UserService
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class TaskManager(
    private val userService: UserService,
    private val eventManager: EventManager
) : CoroutineScope {

    private val exceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            println("TaskManager: Error: ${throwable.stackTraceToString()}")
        }

    override val coroutineContext = Dispatchers.IO + exceptionHandler

    fun init() {
        val executor = Executors.newSingleThreadScheduledExecutor()

        val now = Calendar.getInstance()
        val targetTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        if (now.after(targetTime)) {
            targetTime.add(Calendar.DAY_OF_YEAR, 1)
        }

        val initialDelay = targetTime.timeInMillis - now.timeInMillis

        executor.scheduleAtFixedRate(
            { launch { startDailyTasks() } },
            initialDelay,
            TimeUnit.DAYS.toMillis(1),
            TimeUnit.MILLISECONDS
        )
    }

    private suspend fun startDailyTasks() {
        val paymentDays = userService.getAll()
            .map(UserEntity::paymentDay)
            .filter { it > 0 }
            .distinct()

        paymentDays.forEach { day ->
            eventManager.emit("payment $day")
        }
    }
}
