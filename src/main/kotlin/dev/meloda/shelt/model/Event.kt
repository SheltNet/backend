package dev.meloda.shelt.model

import java.util.*

sealed class Event {
    data class Test(
        val userIds: List<UUID>,
        val message: String?,
    ) : Event()

    data class Expiration(
        val userIds: List<UUID>?,
        val message: String?,
    ) : Event() {
        companion object {
            val ALL get() = Expiration(null, null)
        }
    }

    data class Exhaustion(val userIds: List<UUID>) : Event()

    data class PaymentChange(
        val message: String?,
    ) : Event()

    data class Technical(
        val message: String,
    ) : Event()

    data class Warning(
        val userIds: List<UUID>,
        val message: String,
    ) : Event()

    data class Feature(
        val message: String,
    ) : Event()
}
