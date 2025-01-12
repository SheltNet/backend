package dev.meloda.shelt.exception

data class InvalidIdException(override val message: String) : IllegalArgumentException(message)