package dev.meloda.shelt.validator

import dev.meloda.shelt.base.Validator
import dev.meloda.shelt.common.addIf
import dev.meloda.shelt.model.UserState
import dev.meloda.shelt.model.validation.TokenValidationModel
import dev.meloda.shelt.model.validation.UserValidationModel
import io.ktor.server.plugins.requestvalidation.*
import java.util.*

class UserValidator(private val tokenValidator: TokenValidator) : Validator<UserValidationModel>() {

    override fun validate(item: UserValidationModel): ValidationResult {
        val reasons = mutableListOf<String>()

        with(item) {
            reasons.addIf("id is not proper UUID ($id)") {
                id != null && kotlin.runCatching { UUID.fromString(id) }.getOrNull() == null
            }

            if (token != null) {
                val tokenValidationResult = tokenValidator.validate(
                    TokenValidationModel(
                        id = null,
                        token = token
                    )
                )
                if (tokenValidationResult is ValidationResult.Invalid) {
                    reasons.add(tokenValidationResult.reasons.joinToString())
                }
            }

            reasons.addIf("state's value is illegal ($state)") {
                state != null && state !in UserState.entries.map(UserState::value)
            }
        }

        if (reasons.isEmpty()) {
            return ValidationResult.Valid
        }

        return ValidationResult.Invalid(reasons)
    }
}