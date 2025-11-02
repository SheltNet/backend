package dev.meloda.shelt.model

import kotlinx.serialization.Serializable

@Serializable
sealed class BotEvent {

    @Serializable
    data class Test(val userId: Long, val message: String) : BotEvent()

    @Serializable
    data class Expiration(val userId: Long, val days: Int) : BotEvent()

    @Serializable
    data class Exhaustion(val userId: Long): BotEvent()

    @Serializable
    data class PaymentChange(val userId: Long, val message: String) : BotEvent()

    @Serializable
    data class Technical(val userId: Long, val message: String) : BotEvent()

    @Serializable
    data class Warning(val userId: Long, val message: String) : BotEvent()

    @Serializable
    data class Feature(val userId: Long, val message: String) : BotEvent()
}
