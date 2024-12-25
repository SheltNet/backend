package dev.meloda.vpn.plugin

import com.squareup.moshi.JsonClass
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*

fun Application.configureStatusPages() {
    install(StatusPages) {
        status(HttpStatusCode.TooManyRequests) { call, status ->
            val retryAfter = call.response.headers["Retry-After"]
            call.respond(
                status = status,
                message = TooManyRequestsError(message = "429: Too many requests. Wait for $retryAfter seconds.")
            )
        }

        exception<Throwable> { call, cause ->
            call.respond(
                status = HttpStatusCode.InternalServerError,
                message = InternalServerError(message = cause.stackTraceToString())
            )
        }
    }
}

@JsonClass(generateAdapter = true)
open class BaseError(
    open val code: Int,
    open val message: String
)

@JsonClass(generateAdapter = true)
data class InternalServerError(override val message: String) : BaseError(code = 500, message = message)

@JsonClass(generateAdapter = true)
data class TooManyRequestsError(override val message: String) : BaseError(code = 429, message = message)