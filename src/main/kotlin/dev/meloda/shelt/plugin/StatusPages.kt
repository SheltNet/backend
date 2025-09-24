package dev.meloda.shelt.plugin

import dev.meloda.shelt.common.respondError
import dev.meloda.shelt.exception.InvalidIdException
import dev.meloda.shelt.exception.ItemNotFoundException
import dev.meloda.shelt.model.ApiError
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.requestvalidation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.util.*
import io.ktor.utils.io.*
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.MissingFieldException

@OptIn(ExperimentalSerializationApi::class)
fun Application.configureStatusPages() {
    install(StatusPages) {
        status(HttpStatusCode.NotFound) { call, status ->
            call.response.headers.append("X-Ktor-NotFound", "1")
            call.respond(status, mapOf("error" to "route_not_found", "path" to call.request.path()))
        }

        status(HttpStatusCode.TooManyRequests) { call, status ->
            val retryAfter = call.response.headers["Retry-After"]
            call.respondError(
                status = status,
                error = ApiError(
                    code = status.value,
                    message = "Too many requests. Wait for $retryAfter seconds."
                )
            )
        }

        exception<InvalidIdException> { call, cause ->
            cause.printStackTrace()

            val status = HttpStatusCode.BadRequest

            call.respondError(
                status = status,
                error = ApiError(
                    code = status.value,
                    message = cause.message
                )
            )
        }

        exception<RequestValidationException> { call, cause ->
            cause.printStackTrace()

            val status = HttpStatusCode.BadRequest
            call.respondError(
                status = status,
                error = ApiError(
                    code = status.value,
                    message = "Failed validation: ${cause.reasons.joinToString()}"
                )
            )
        }

        exception<BadRequestException> { call, cause ->
            cause.printStackTrace()

            val status = HttpStatusCode.BadRequest

            @OptIn(InternalAPI::class)
            when (val rootCause = cause.rootCause) {
                null -> Unit

                is MissingFieldException -> {
                    call.respondError(
                        status = status,
                        error = ApiError(
                            code = status.value,
                            message = "Missing fields: ${rootCause.missingFields.joinToString()}"
                        )
                    )
                }

                else -> throw rootCause
            }

            call.respondError(
                status = status,
                error = ApiError(
                    code = status.value,
                    message = "Bad request: ${cause.message}"
                )
            )
        }

        exception<ItemNotFoundException> { call, cause ->
            cause.printStackTrace()

            val status = HttpStatusCode.NotFound
            call.respondError(
                status = status,
                error = ApiError(
                    code = status.value,
                    message = cause.message
                )
            )
        }

        exception<Throwable> { call, cause ->
            cause.printStackTrace()
            call.respondError(
                status = HttpStatusCode.InternalServerError,
                error = ApiError(
                    code = HttpStatusCode.InternalServerError.value,
                    message = "Internal Server Error"
                )
            )
        }
    }
}
