package dev.meloda.shelt.exception

data class ItemNotFoundException(override val message: String) : Throwable(message)