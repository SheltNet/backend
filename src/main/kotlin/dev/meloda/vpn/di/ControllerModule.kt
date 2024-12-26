package dev.meloda.vpn.di

import dev.meloda.vpn.controller.ServerController
import dev.meloda.vpn.controller.SubscriptionController
import dev.meloda.vpn.controller.XUIController
import dev.meloda.vpn.controller.UserController
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val controllerModule = module {
    singleOf(::XUIController)
    singleOf(::ServerController)
    singleOf(::UserController)
    singleOf(::SubscriptionController)
}