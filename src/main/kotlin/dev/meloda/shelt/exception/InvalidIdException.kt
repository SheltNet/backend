package dev.meloda.shelt.exception

import io.ktor.server.plugins.*

data class InvalidIdException(override val message: String) : BadRequestException(message)
