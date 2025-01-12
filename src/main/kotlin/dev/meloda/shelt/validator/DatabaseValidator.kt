package dev.meloda.shelt.validator

import dev.meloda.shelt.base.Validator
import dev.meloda.shelt.model.validation.DatabaseValidationModel
import io.ktor.server.plugins.requestvalidation.*

class DatabaseValidator(
    private val serverValidator: ServerValidator,
    private val tokenValidator: TokenValidator,
    private val userValidator: UserValidator,
    private val subscriptionValidator: SubscriptionValidator,
) : Validator<DatabaseValidationModel>() {

    override fun validate(item: DatabaseValidationModel): ValidationResult {
        val reasons = mutableListOf<String>()

        with(item) {
            if (servers != null) {
                val serversValidationResults = serverValidator.validateAll(servers)
                if (serversValidationResults is ValidationResult.Invalid) {
                    reasons += "servers: ${serversValidationResults.reasons.joinToString()}"
                }
            }

            if (tokens != null) {
                val tokensValidationResults = tokenValidator.validateAll(tokens)
                if (tokensValidationResults is ValidationResult.Invalid) {
                    reasons += "tokens: ${tokensValidationResults.reasons.joinToString()}"
                }
            }

            if (users != null) {
                val usersValidationResults = userValidator.validateAll(users)
                if (usersValidationResults is ValidationResult.Invalid) {
                    reasons += "users: ${usersValidationResults.reasons.joinToString()}"
                }
            }

            if (subscriptions != null) {
                val subscriptionsValidationResults = subscriptionValidator.validateAll(subscriptions)
                if (subscriptionsValidationResults is ValidationResult.Invalid) {
                    reasons += "subscriptions: ${subscriptionsValidationResults.reasons.joinToString()}"
                }
            }
        }

        if (reasons.isEmpty()) {
            return ValidationResult.Valid
        }

        return ValidationResult.Invalid(reasons)
    }
}