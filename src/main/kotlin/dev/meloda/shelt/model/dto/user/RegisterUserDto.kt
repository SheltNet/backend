package dev.meloda.shelt.model.dto.user

import kotlinx.serialization.Serializable

@Serializable
data class RegisterUserDto(
    val tgId: Long,
    val inviteToken: String
)
