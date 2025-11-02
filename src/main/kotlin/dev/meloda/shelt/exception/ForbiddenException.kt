package dev.meloda.shelt.exception

data class ForbiddenException(override val message: String) : IllegalStateException(message)
