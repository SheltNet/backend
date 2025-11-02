package dev.meloda.shelt.common

import dev.meloda.shelt.common.ApiKeyAuthenticationProvider.Config
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.exception.ForbiddenException
import io.ktor.server.auth.*

class ApiKeyAuthenticationProvider internal constructor(config: Config = Config()) : AuthenticationProvider(config) {

    override suspend fun onAuthenticate(context: AuthenticationContext) {
        val headers = context.call.request.headers
        if (!headers.contains(HEADER_TAG) || headers[HEADER_TAG] != Environment.apiKey) {
            throw ForbiddenException("Wrong api key. F off")
        }
    }

    class Config internal constructor(name: String? = null) : AuthenticationProvider.Config(name)

    companion object {
        private const val HEADER_TAG = "X-API-KEY"
    }
}

fun AuthenticationConfig.apiKey(
    name: String? = null,
    configure: Config.() -> Unit = {}
) {
    val provider = ApiKeyAuthenticationProvider(Config(name).apply(configure))
    register(provider)
}
