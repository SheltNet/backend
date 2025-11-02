package dev.meloda.shelt.validator

import dev.meloda.shelt.base.Validator
import dev.meloda.shelt.common.addIf
import dev.meloda.shelt.model.validation.InviteValidationModel
import io.ktor.server.plugins.requestvalidation.*
import java.util.*

class InviteValidator : Validator<InviteValidationModel>() {

    override fun validate(item: InviteValidationModel): ValidationResult {
        val reasons = mutableListOf<String>()

        with(item) {
            reasons.addIf("id is not proper UUID ($id)") {
                id != null && kotlin.runCatching { UUID.fromString(id) }.getOrNull() == null
            }
        }

        if (reasons.isEmpty()) {
            return ValidationResult.Valid
        }
        return ValidationResult.Invalid(reasons)
    }

    override fun setup(): RequestValidationConfig.() -> Unit = {}
}
