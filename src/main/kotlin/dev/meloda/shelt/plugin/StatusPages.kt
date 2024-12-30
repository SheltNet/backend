package dev.meloda.shelt.plugin

import dev.meloda.shelt.model.InternalServerError
import dev.meloda.shelt.model.TooManyRequestsError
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
                message = TooManyRequestsError(message = "Too many requests. Wait for $retryAfter seconds.")
            )
        }

        exception<Throwable> { call, cause ->
            cause.printStackTrace()
            call.respond(
                status = HttpStatusCode.InternalServerError,
                message = InternalServerError(message = "Internal Server Error")
            )
        }
    }
}