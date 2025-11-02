package dev.meloda.shelt.validator

import dev.meloda.shelt.base.Validator
import dev.meloda.shelt.model.dto.ImportModel
import dev.meloda.shelt.model.validation.DatabaseValidationModel
import dev.meloda.shelt.model.validation.InviteValidationModel
import dev.meloda.shelt.model.validation.NodeValidationModel
import dev.meloda.shelt.model.validation.UserValidationModel
import io.ktor.server.plugins.requestvalidation.*

class DatabaseValidator(
    private val inviteValidator: InviteValidator,
    private val nodeValidator: NodeValidator,
    private val userValidator: UserValidator,
) : Validator<DatabaseValidationModel>() {

    override fun validate(item: DatabaseValidationModel): ValidationResult {
        val reasons = mutableListOf<String>()

        with(item) {
            if (invites != null) {
                val invitesValidationResults = inviteValidator.validateAll(invites)
                if (invitesValidationResults is ValidationResult.Invalid) {
                    reasons += "invites: ${invitesValidationResults.reasons.joinToString()}"
                }
            }

            if (nodes != null) {
                val nodesValidationResults = nodeValidator.validateAll(nodes)
                if (nodesValidationResults is ValidationResult.Invalid) {
                    reasons += "nodes: ${nodesValidationResults.reasons.joinToString()}"
                }
            }

            if (users != null) {
                val usersValidationResults = userValidator.validateAll(users)
                if (usersValidationResults is ValidationResult.Invalid) {
                    reasons += "users: ${usersValidationResults.reasons.joinToString()}"
                }
            }
        }

        if (reasons.isEmpty()) {
            return ValidationResult.Valid
        }

        return ValidationResult.Invalid(reasons)
    }

    override fun setup(): RequestValidationConfig.() -> Unit = {
        validate<ImportModel> { model ->
            validate(
                DatabaseValidationModel(
                    invites = model.invites?.map { body ->
                        with(body) {
                            InviteValidationModel(
                                id = id
                            )
                        }
                    },
                    nodes = model.nodes?.map { body ->
                        with(body) {
                            NodeValidationModel.Base(
                                id = id,
                                name = name,
                                ip = ip,
                                port = port,
                                apiPort = apiPort,
                                url = url,
                                location = location,
                                status = status
                            )
                        }
                    },
                    users = model.users?.map { body ->
                        with(body) {
                            UserValidationModel.Base(
                                id = id,
                            )
                        }
                    }
                )
            )
        }
    }
}
