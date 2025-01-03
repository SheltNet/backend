package dev.meloda.shelt.di

import dev.meloda.shelt.controller.*
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val controllerModule = module {
    singleOf(::XUIController)
    singleOf(::ServerController)
    singleOf(::UserController)
    singleOf(::SubscriptionController)
    singleOf(::TokenController)
    singleOf(::DatabaseController)
}