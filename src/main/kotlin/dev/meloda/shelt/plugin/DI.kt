package dev.meloda.shelt.plugin

import dev.meloda.shelt.di.applicationModule
import io.ktor.server.application.*
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureDI() {
    install(Koin) {
        slf4jLogger()
        modules(applicationModule)
    }
}
