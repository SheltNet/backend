package dev.meloda.shelt.model

enum class UserState(val value: Int) {
    TOKEN(10),
    REGISTERED(20),
    PICK_SERVERS(30),
    CONFIRM_PICK(40),
    DONE(50);

    companion object {
        fun parse(value: Int): UserState = entries.firstOrNull { it.value == value }
            ?: throw NoSuchElementException("UserState contains no element matching value: $value")

        fun parseOrNull(value: Int): UserState? = entries.firstOrNull { it.value == value }
    }
}
