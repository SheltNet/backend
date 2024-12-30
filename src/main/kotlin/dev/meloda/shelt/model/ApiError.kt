package dev.meloda.shelt.model

import dev.meloda.shelt.annotation.Exclude

open class ApiError(
    val code: Int,
    @Exclude open val message: String
)

data class InternalServerError(override val message: String) : ApiError(code = 500, message = message)
data class TooManyRequestsError(override val message: String) : ApiError(code = 429, message = message)