package dev.meloda.shelt.common

import org.mindrot.jbcrypt.BCrypt
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

// TODO: 03.01.2025, Danil Nikolaev: use?
object EncryptUtils {

    fun urlEncode(s: String) = URLEncoder.encode(s, Charsets.UTF_8.name())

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

    fun randomShortId(bytes: Int = 8): String {
        require(bytes in 1..16)
        val r = SecureRandom()
        val buf = ByteArray(bytes)
        r.nextBytes(buf)
        val sb = StringBuilder(bytes * 2)
        for (b in buf) sb.append(String.format("%02x", b))
        return sb.toString()
    }

    fun randomShortIds(count: Int = 1, bytes: Int = 8): List<String> =
        List(count) { randomShortId(bytes) }

    fun sha256Hex(bytes: ByteArray): String {
        return MessageDigest
            .getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }
}
