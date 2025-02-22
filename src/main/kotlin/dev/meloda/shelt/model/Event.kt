package dev.meloda.shelt.model

import kotlinx.serialization.Serializable

@Serializable
sealed class Event {

    @Serializable
    data class Test(val userId: Long, val message: String) : Event()

    @Serializable
    data class Payment(val userId: Long, val days: Int) : Event()

    @Serializable
    data class PaymentChange(val userId: Long, val message: String) : Event()

    @Serializable
    data class Technical(val userId: Long, val message: String) : Event()

    @Serializable
    data class Warning(val userId: Long, val message: String) : Event()

    @Serializable
    data class Feature(val userId: Long, val message: String) : Event()
}
