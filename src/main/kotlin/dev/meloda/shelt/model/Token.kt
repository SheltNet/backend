package dev.meloda.shelt.model

import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.model.entity.TokenEntity
import kotlinx.serialization.Serializable

@Serializable
data class Token(
    val id: String,
    val token: String,
    val type: Int
) {

    fun asEntity(): TokenEntity = TokenEntity(
        id = id.toUUID(),
        token = token,
        type = type
    )
}
