package dev.meloda.shelt.common

import dev.meloda.shelt.exception.InvalidIdException
import dev.meloda.shelt.model.ApiError
import dev.meloda.shelt.model.ApiResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

suspend inline fun <reified T> RoutingContext.respondSuccess(
    status: HttpStatusCode = HttpStatusCode.OK,
    noinline response: () -> T
) = respondSuccess(
    call = call,
    status = status,
    response = response
)

suspend fun RoutingContext.respondError(
    status: HttpStatusCode = HttpStatusCode.OK, error: () -> ApiError
) {
    call.respondError(
        status = status,
        error = error
    )
}

suspend inline fun <reified T> respondSuccess(
    call: ApplicationCall,
    status: HttpStatusCode = HttpStatusCode.OK,
    response: () -> T
) {
    respond(
        call = call,
        status = status,
        message = ApiResponse.success(response.invoke())
    )
}

suspend fun ApplicationCall.respondError(
    status: HttpStatusCode = HttpStatusCode.OK,
    error: () -> ApiError
) {
    respond(
        call = this,
        status = status,
        message = ApiResponse.error(error.invoke())
    )
}

suspend fun ApplicationCall.respondError(
    status: HttpStatusCode = HttpStatusCode.OK,
    error: ApiError
) {
    respond(
        call = this,
        status = status,
        message = ApiResponse.error(error)
    )
}

suspend inline fun <reified T : Any> respond(
    call: ApplicationCall,
    status: HttpStatusCode = HttpStatusCode.OK,
    message: T
) {
    call.respond(
        status = status,
        message = message
    )
}

fun getEnvOrThrow(name: String): String = System.getenv(name)

fun getEnvOrNull(name: String): String? = runCatching {
    getEnvOrThrow(name)
}.fold(
    onSuccess = { env -> env },
    onFailure = { null }
)

fun getEnvOrElse(name: String, defaultValue: () -> String): String = getEnvOrNull(name) ?: defaultValue()

fun <T> MutableList<T>.addIf(element: T, condition: () -> Boolean) {
    if (condition.invoke()) add(element)
}

fun String.toUUID(): UUID = kotlin.runCatching {
    UUID.fromString(this)
}.getOrNull() ?: throw InvalidIdException("id is not proper UUID ($this)")

fun String.asLong(): Long = kotlin.runCatching {
    toLong()
}.getOrNull() ?: throw InvalidIdException("id is not proper Long ($this)")