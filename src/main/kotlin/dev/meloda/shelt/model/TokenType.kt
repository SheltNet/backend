package dev.meloda.shelt.model

enum class TokenType(val value: Int) {
    SIMPLE(0),
    ADVANCED(10);

    companion object {
        fun parse(value: Int): TokenType = entries.firstOrNull { it.value == value }
            ?: throw NoSuchElementException("TokenType contains no element matching value: $value")
    }
}
