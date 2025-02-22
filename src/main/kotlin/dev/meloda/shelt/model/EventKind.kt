package dev.meloda.shelt.model

import dev.meloda.shelt.exception.ItemNotFoundException

enum class EventKind(val value: String) {
    Test("test"),

    Payment("payment"),
    PaymentChange("payment_change"),
    Technical("technical"),
    Warning("warning"),
    Feature("feature");

    companion object {
        fun parse(value: String): EventKind = entries.firstOrNull { it.value == value }
            ?: throw ItemNotFoundException("Unknown EventKind with value $value")

        fun parseOrNull(value: String): EventKind? = entries.firstOrNull { it.value == value }
    }
}
