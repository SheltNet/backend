package dev.meloda.shelt.common

import dev.meloda.shelt.exception.InvalidIdException
import dev.meloda.shelt.model.ApiError
import dev.meloda.shelt.model.ApiResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.util.logging.*
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.Column
import org.jetbrains.exposed.sql.statements.UpdateBuilder
import java.util.*

suspend inline fun <reified T> RoutingContext.respondSuccess(
    status: HttpStatusCode = HttpStatusCode.OK,
    noinline response: () -> T,
) = respondSuccess(
    call = call,
    status = status,
    response = response
)

suspend fun RoutingContext.respondError(
    status: HttpStatusCode = HttpStatusCode.OK,
    error: () -> String,
) {
    call.respondError(
        status = status,
        error = ApiError(
            code = status.value,
            message = error()
        )
    )
}

suspend inline fun <reified T> respondSuccess(
    call: ApplicationCall,
    status: HttpStatusCode = HttpStatusCode.OK,
    response: () -> T,
) {
    respond(
        call = call,
        status = status,
        message = ApiResponse.success(response.invoke())
    )
}

suspend fun ApplicationCall.respondError(
    status: HttpStatusCode = HttpStatusCode.OK,
    error: () -> ApiError,
) {
    respond(
        call = this,
        status = status,
        message = ApiResponse.error(error.invoke())
    )
}

suspend fun ApplicationCall.respondError(
    status: HttpStatusCode = HttpStatusCode.OK,
    error: ApiError,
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
    message: T,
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

fun String.toUUIDOrNull(): UUID? = kotlin.runCatching {
    UUID.fromString(this)
}.getOrNull()

fun String.toUUID(): UUID = toUUIDOrNull() ?: throw InvalidIdException("id is not proper UUID ($this)")

fun String.asLong(): Long = kotlin.runCatching {
    toLong()
}.getOrNull() ?: throw InvalidIdException("id is not proper Long ($this)")

@JvmName("setIfExists")
fun <S : Any, O : Any> UpdateBuilder<O>.setIfExists(column: Column<S>, value: Field<S>) {
    if (value.exists()) {
        this[column] = value.valueNotNull()
    }
}

@JvmName("setIfExistsNullableColumn")
fun <S : Any, O : Any> UpdateBuilder<O>.setIfExists(column: Column<S?>, value: Field<S>) {
    if (value.exists()) {
        this[column] = value.value()
    }
}

@JvmName("setIfExistsNullableColumnNullableValue")
fun <S : Any, O : Any> UpdateBuilder<O>.setIfExists(column: Column<S?>, value: Field<S?>) {
    if (value.exists()) {
        this[column] = value.value()
    }
}

@JvmName("setIfNotNullValue")
fun <S : Any, O : Any> UpdateBuilder<O>.setIfNotNull(column: Column<S>, value: S?) {
    if (value != null) {
        this[column] = value
    }
}

@JvmName("setIfNotNullNullableValue")
fun <S : Any, O : Any> UpdateBuilder<O>.setIfNotNull(column: Column<S?>, value: S?) {
    if (value != null) {
        this[column] = value
    }
}

@JvmName("setIfNotNullEntityIDValue")
fun <S : Any, O : Any> UpdateBuilder<O>.setIfNotNull(column: Column<EntityID<S>>, value: S?) {
    if (value != null) {
        this[column] = value
    }
}

fun Logger.debugTag(tag: String, message: String) {
    this.debug("[$tag]: $message")
}

fun Logger.debugTag(tag: String, message: String, vararg arguments: Any?) {
    this.debug("[$tag]: $message", *arguments)
}

fun Logger.errorTag(tag: String, message: String) {
    this.error("[$tag]: ERROR: $message")
}

fun Logger.errorTag(tag: String, message: String, vararg arguments: Any?) {
    this.error("[$tag]: ERROR: $message", *arguments)
}
