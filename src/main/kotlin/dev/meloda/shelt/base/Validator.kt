package dev.meloda.shelt.base

import io.ktor.server.plugins.requestvalidation.*

abstract class Validator<T> {

    abstract fun validate(item: T): ValidationResult

    open fun validateAll(items: List<T>): ValidationResult {
        val results = items.map(::validate)
        return if (results.none { it is ValidationResult.Invalid }) {
            ValidationResult.Valid
        } else {
            val invalidIndexes = results.mapIndexedNotNull { index, result ->
                if (result is ValidationResult.Invalid) {
                    index
                } else null
            }

            results.filterIsInstance<ValidationResult.Invalid>()
                .mapIndexed { index, it ->
                    "${invalidIndexes[index]}: ${it.reasons.joinToString()}"
                }.let(ValidationResult::Invalid)
        }
    }

    open fun setup(): RequestValidationConfig.() -> Unit = {}
}
