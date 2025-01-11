package dev.meloda.shelt.di

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {
    single<Json> {
        Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true

            @OptIn(ExperimentalSerializationApi::class)
            allowTrailingComma = true
        }
    }
}