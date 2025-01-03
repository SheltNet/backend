package dev.meloda.shelt.common

import org.mindrot.jbcrypt.BCrypt

// TODO: 03.01.2025, Danil Nikolaev: use?
object EncryptUtils {

    fun encrypt(password: String): String {
        return BCrypt.hashpw(password, BCrypt.gensalt())
    }

    fun decrypt(plaintext: String, hashed: String): Boolean {
        return runCatching {
            BCrypt.checkpw(plaintext, hashed)
        }.fold(
            onSuccess = { it },
            onFailure = { false }
        )
    }
}