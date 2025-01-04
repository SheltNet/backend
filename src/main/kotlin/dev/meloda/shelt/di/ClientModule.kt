package dev.meloda.shelt.di

import com.google.gson.ExclusionStrategy
import com.google.gson.FieldAttributes
import dev.meloda.shelt.annotation.Exclude
import dev.meloda.shelt.xui.request.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.cookies.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.gson.*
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
                gson {
                    setPrettyPrinting()
                    serializeNulls()

                    setExclusionStrategies(
                        object : ExclusionStrategy {
                            override fun shouldSkipField(f: FieldAttributes): Boolean {
                                return f.getAnnotation(Exclude::class.java) != null
                            }

                            override fun shouldSkipClass(clazz: Class<*>): Boolean = false
                        }
                    )
                }
            }
        }
    }

    singleOf(::LogInRequest)
    singleOf(::GetInboundsRequest)
    singleOf(::GetInboundByIdRequest)
    singleOf(::AddClientToInboundRequest)
    singleOf(::DeleteClientFromInboundRequest)
    singleOf(::GetOnlineClientsRequest)
}