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
    ): Result<XUIResponse<Nothing>> {
        return kotlin.runCatching {
            client.submitForm(
                url = "$baseUrl/login",
                formParameters = parameters {
                    append("username", userName)
                    append("password", password)
                }
            ).body()
        }
    }
}