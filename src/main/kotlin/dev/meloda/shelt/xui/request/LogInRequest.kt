package dev.meloda.shelt.xui.request

import dev.meloda.shelt.xui.model.XUIResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.forms.*
import io.ktor.http.*

class LogInRequest(private val client: HttpClient) {

    suspend operator fun invoke(
        baseUrl: String,
        userName: String,
        password: String
    ): Result<Pair<XUIResponse<Nothing>, String>> {
        return kotlin.runCatching {
            val response = client.submitForm(
                url = "$baseUrl/login",
                formParameters = parameters {
                    append("username", userName)
                    append("password", password)
                }
            )

            val cookieHeader = response.headers["Set-Cookie"]!!
            val body: XUIResponse<Nothing> = response.body()
            body to cookieHeader
        }
    }
}