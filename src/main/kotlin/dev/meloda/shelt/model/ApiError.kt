package dev.meloda.shelt.model

import kotlinx.serialization.Serializable

@Suppress("unused")
@Serializable
open class ApiError(val code: Int)

@Serializable
data class InternalServerError(val message: String) : ApiError(code = 500)

@Serializable
data class TooManyRequestsError(val message: String) : ApiError(code = 429)