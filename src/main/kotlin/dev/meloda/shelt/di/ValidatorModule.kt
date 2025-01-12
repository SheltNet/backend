package dev.meloda.shelt.di

import dev.meloda.shelt.validator.*
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val validatorModule = module {
    singleOf(::TokenValidator)
    singleOf(::UserValidator)
    singleOf(::ServerValidator)
    singleOf(::SubscriptionValidator)
    singleOf(::DatabaseValidator)
}