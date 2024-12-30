package dev.meloda.shelt.di

import dev.meloda.shelt.service.TokenService
import dev.meloda.shelt.service.ServerService
import dev.meloda.shelt.service.SubscriptionService
import dev.meloda.shelt.service.UserService
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val serviceModule = module {
    singleOf(::ServerService)
    singleOf(::UserService)
    singleOf(::SubscriptionService)
    singleOf(::TokenService)
}