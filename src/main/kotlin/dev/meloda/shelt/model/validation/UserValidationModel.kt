package dev.meloda.shelt.model.validation

data class UserValidationModel(
    val id: String?,
    val token: String?,
    val state: Int?
)