package dev.meloda.shelt.validator

import dev.meloda.shelt.base.Validator
import dev.meloda.shelt.common.addIf
import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.dto.user.*
import dev.meloda.shelt.model.validation.UserValidationModel
import io.ktor.server.plugins.requestvalidation.*
import kotlinx.datetime.Instant
import java.util.*

class UserValidator : Validator<UserValidationModel>() {

    override fun validate(item: UserValidationModel): ValidationResult {
        val reasons = mutableListOf<String>()

        when (item) {
            is UserValidationModel.Base -> {
                with(item) {
                    reasons.addIf("id is not proper UUID ($id)") {
                        id != null && runCatching { UUID.fromString(id) }.getOrNull() == null
                    }
                }
            }

            is UserValidationModel.Register -> {
                with(item) {
                    reasons.addIf("inviteToken should not be empty") {
                        inviteToken.trim().isEmpty()
                    }
                }
            }

            is UserValidationModel.UpdateStatus -> {
                with(item) {
                    reasons.addIf("status must be one of the following values: [${UserStatus.entries.joinToString(", ")}]") {
                        status !in UserStatus.entries.map(UserStatus::name)
                    }
                }
            }

            is UserValidationModel.UpdateExpiredAt -> {
                with(item) {
                    reasons.addIf("expiredAt must be proper date") {
                        if (expiredAt == null) false
                        else try {
                            Instant.parse(expiredAt)
                            false
                        } catch (_: Exception) {
                            true
                        }
                    }
                }
            }

            is UserValidationModel.Import -> {
                with(item) {
                    reasons.addIf("id is not proper UUID ($id)") {
                        id != null && runCatching { UUID.fromString(id) }.getOrNull() == null
                    }
                }
            }
        }

        if (reasons.isEmpty()) {
            return ValidationResult.Valid
        }

        return ValidationResult.Invalid(reasons)
    }

    override fun setup(): RequestValidationConfig.() -> Unit = {
        validate<CreateUserDto> { body ->
            validate(
                UserValidationModel.Base(
                    id = body.id
                )
            )
        }

        validate<List<CreateUserDto>> { bodies ->
            validateAll(
                bodies.map { body ->
                    UserValidationModel.Base(
                        id = body.id,
                    )
                }
            )
        }

        // TODO: 27-Sep-25, Danil Nikolaev: properly validate
        validate<UpdateUserDto> { body ->
            validate(
                with(body) {
                    UserValidationModel.Base(
                        id = null,
                    )
                }
            )
        }

        validate<RegisterUserDto> { body ->
            validate(
                with(body) {
                    UserValidationModel.Register(
                        tgId = tgId,
                        inviteToken = inviteToken,
                    )
                }
            )
        }

        validate<UserUpdateStatusDto> { body ->
            validate(UserValidationModel.UpdateStatus(status = body.status))
        }

        validate<UserUpdateExpiredAtDto> { body ->
            validate(UserValidationModel.UpdateExpiredAt(expiredAt = body.expiredAt))
        }

        validate<BatchImportUserDto> { body ->
            validateAll(
                body.users.map { body ->
                    with(body) {
                        UserValidationModel.Import(
                            id = id
                        )
                    }
                }
            )
        }
    }
}
