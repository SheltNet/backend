package dev.meloda.shelt.di

import dev.meloda.shelt.controller.*
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val controllerModule = module {
    singleOf(::UserController)
    singleOf(::InviteController)
    singleOf(::DatabaseController)
    singleOf(::NodeController)
    singleOf(::SubscriptionController)
    singleOf(::EventController)
}
