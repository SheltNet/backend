package dev.meloda.shelt.model.validation

sealed class UserValidationModel {
    data class Base(
        val id: String?,
    ) : UserValidationModel()

    data class Register(
        val tgId: Long,
        val inviteToken: String,
    ) : UserValidationModel()

    data class UpdateStatus(
        val status: String,
    ) : UserValidationModel()

    data class UpdateExpiredAt(
        val expiredAt: String?,
    ) : UserValidationModel()

    data class Import(
        val id: String?,
    ) : UserValidationModel()
}
