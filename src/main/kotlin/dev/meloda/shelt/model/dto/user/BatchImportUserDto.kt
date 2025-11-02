package dev.meloda.shelt.model.dto.user

import kotlinx.serialization.Serializable

@Serializable
data class BatchImportUserDto(val users: List<UserDto>)
