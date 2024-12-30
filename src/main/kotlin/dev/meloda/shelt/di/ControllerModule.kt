package dev.meloda.shelt.di

import dev.meloda.shelt.controller.ServerController
import dev.meloda.shelt.controller.SubscriptionController
import dev.meloda.shelt.controller.XUIController
import dev.meloda.shelt.controller.UserController
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val controllerModule = module {
    singleOf(::XUIController)
    singleOf(::ServerController)
    singleOf(::UserController)
    singleOf(::SubscriptionController)
}