package dev.meloda.shelt.model

import kotlinx.serialization.Serializable

@Serializable
sealed class EventBody {

    @Serializable
    data class Test(
        val userIds: List<String>,
        val message: String?,
    ) : EventBody()

    @Serializable
    data class Expiration(
        val userIds: List<String>?,
        val message: String?,
    ) : EventBody()

    @Serializable
    data class Exhaustion(
        val userIds: List<String>,
    ) : EventBody()

    @Serializable
    data class PaymentChange(
        val message: String?,
    ) : EventBody()

    @Serializable
    data class Technical(
        val message: String,
    ) : EventBody()

    @Serializable
    data class Warning(
        val userIds: List<String>,
        val message: String,
    ) : EventBody()

    @Serializable
    data class Feature(
        val message: String,
    ) : EventBody()
}
