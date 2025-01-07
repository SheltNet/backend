package dev.meloda.shelt.utils

object Utils {

    fun generateRandomString(length: Int, charset: String? = null): String {
        val characters = charset ?: "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        val builder = StringBuilder()
        for (i in 0 until length) {
            builder.append(characters.random())
        }

        return builder.toString()
    }
}