package dev.meloda.shelt.model.entity

import dev.meloda.shelt.model.Token
import java.util.*

data class TokenEntity(
    val id: UUID,
    val token: String,
    val type: Int
) {

    fun asPresentation(): Token = Token(
        id = id.toString(),
        token = token,
        type = type
    )
}
