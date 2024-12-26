package dev.meloda.vpn.di

import dev.meloda.vpn.service.ServerService
import dev.meloda.vpn.service.SubscriptionService
import dev.meloda.vpn.service.UserService
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val serviceModule = module {
    singleOf(::ServerService)
    singleOf(::UserService)
    singleOf(::SubscriptionService)
}