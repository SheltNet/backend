package dev.meloda.shelt.common

import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.logger
import dev.meloda.shelt.model.Event
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class UserExpirationNotifier(
    private val eventManager: EventManager,
) : CoroutineScope {

    private val exceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            logger.errorTag(TAG, throwable.stackTraceToString())
        }

    override val coroutineContext = Dispatchers.IO + exceptionHandler

    fun init() {
        if (!Environment.enablePaymentNotifier) {
            logger.debugTag(TAG, "EXPIRATION NOTIFIER WAS NOT ENABLED")
            return
        }

        logger.debugTag(TAG, "STARTED")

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

        val executor = Executors.newSingleThreadScheduledExecutor()
        executor.scheduleAtFixedRate(
            { launch { notifyUsers() } },
            initialDelay,
            TimeUnit.DAYS.toMillis(1),
            TimeUnit.MILLISECONDS
        )
    }

    private suspend fun notifyUsers() {
        logger.debugTag(TAG, "JOB STARTED")
        eventManager.handleEvent(Event.Expiration.ALL)
    }

    companion object {
        private const val TAG = "USER EXPIRATION NOTIFIER"
    }
}
