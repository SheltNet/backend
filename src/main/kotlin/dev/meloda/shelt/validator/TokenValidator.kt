package dev.meloda.shelt.validator

import dev.meloda.shelt.base.Validator
import dev.meloda.shelt.common.Constants
import dev.meloda.shelt.common.addIf
import dev.meloda.shelt.model.validation.TokenValidationModel
import io.ktor.server.plugins.requestvalidation.*
import java.util.*

class TokenValidator : Validator<TokenValidationModel>() {

    override fun validate(item: TokenValidationModel): ValidationResult {
        val reasons = mutableListOf<String>()

        with(item) {
            reasons.addIf("id is not proper UUID ($id)") {
                id != null && kotlin.runCatching { UUID.fromString(id) }.getOrNull() == null
            }

            reasons.addIf("token's length is too small (${token?.length} < ${Constants.TOKEN_MIN_LENGTH})") {
                token != null && token.trim().length < Constants.TOKEN_MIN_LENGTH
            }
        }

        if (reasons.isEmpty()) {
            return ValidationResult.Valid
        }

        return ValidationResult.Invalid(reasons)
    }
}