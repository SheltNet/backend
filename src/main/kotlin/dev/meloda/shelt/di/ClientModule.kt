package dev.meloda.shelt.di

import dev.meloda.shelt.xui.request.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.cookies.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val networkClientModule = module {
    single<HttpClient> {
        HttpClient(CIO) {
            install(HttpCookies)
            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.BODY
            }
            CurlUserAgent()

            install(ContentNegotiation) {
                json(get<Json>())
            }
        }
    }

    singleOf(::LogInRequest)
    singleOf(::GetInboundsRequest)
    singleOf(::GetInboundByIdRequest)
    singleOf(::AddClientToInboundRequest)
    singleOf(::DeleteClientFromInboundRequest)
    singleOf(::GetOnlineClientsRequest)
    singleOf(::GetClientTrafficByEmail)
}
