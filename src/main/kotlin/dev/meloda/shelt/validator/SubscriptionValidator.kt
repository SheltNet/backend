package dev.meloda.shelt.validator

import dev.meloda.shelt.base.Validator
import dev.meloda.shelt.common.Constants
import dev.meloda.shelt.common.addIf
import dev.meloda.shelt.model.validation.SubscriptionValidationModel
import dev.meloda.shelt.model.validation.TokenValidationModel
import io.ktor.server.plugins.requestvalidation.*
import java.util.*

class SubscriptionValidator(
    private val tokenValidator: TokenValidator
) : Validator<SubscriptionValidationModel>() {

    override fun validate(item: SubscriptionValidationModel): ValidationResult {
        val reasons = mutableListOf<String>()

        with(item) {
            reasons.addIf("id is not proper UUID ($id)") {
                id != null && kotlin.runCatching { UUID.fromString(id) }.getOrNull() == null
            }

            if (userToken != null) {
                val tokenValidationResult = tokenValidator.validate(
                    TokenValidationModel(
                        id = null,
                        token = userToken
                    )
                )
                if (tokenValidationResult is ValidationResult.Invalid) {
                    reasons.add(tokenValidationResult.reasons.joinToString())
                }
            }

            reasons.addIf("subscription's length is too small (${subscription?.length} < ${Constants.SUBSCRIPTION_MIN_LENGTH})") {
                subscription != null && subscription.length < Constants.SUBSCRIPTION_MIN_LENGTH
            }
        }

        if (reasons.isEmpty()) {
            return ValidationResult.Valid
        }

        return ValidationResult.Invalid(reasons)
    }
}