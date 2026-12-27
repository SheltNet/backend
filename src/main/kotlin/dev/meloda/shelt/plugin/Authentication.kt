package dev.meloda.shelt.plugin

import dev.meloda.shelt.config.Environment
import io.ktor.server.application.*
import io.ktor.server.auth.*
import java.security.MessageDigest

fun Application.configureAuthentication() {
    install(Authentication) {
        bearer {
            authenticate { credential ->
                val valid = MessageDigest.isEqual(
                    Environment.apiKey.toByteArray(),
                    credential.token.toByteArray(),
                )

                if (valid) UserIdPrincipal("api-client") else null
            }
        }
    }
}
