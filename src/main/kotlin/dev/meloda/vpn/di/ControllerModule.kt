package dev.meloda.vpn.di

import dev.meloda.vpn.controller.AnotherController
import dev.meloda.vpn.controller.TestController
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val controllerModule = module {
    singleOf(::TestController)
    singleOf(::AnotherController)
}