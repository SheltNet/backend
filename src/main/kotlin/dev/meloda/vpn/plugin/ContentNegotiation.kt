package dev.meloda.vpn.plugin

import dev.meloda.vpn.common.MoshiConverter
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import org.koin.ktor.ext.get

fun Application.configureContentNegotiation() {
    install(ContentNegotiation) {
        register(
            ContentType.Application.Json,
            this@configureContentNegotiation.get<MoshiConverter>()
        )
    }
}
