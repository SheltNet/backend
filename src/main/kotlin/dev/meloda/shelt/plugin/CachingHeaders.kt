package dev.meloda.shelt.plugin

import io.ktor.server.application.*
import io.ktor.server.plugins.cachingheaders.*

fun Application.configureCachingHeaders() {
    install(CachingHeaders) {
//        options { _, content ->
//            when (content.contentType?.withoutParameters()) {
//                ContentType.Application.Json -> CachingOptions(CacheControl.MaxAge(maxAgeSeconds = 30))
//                else -> null
//            }
//        }
    }
}
