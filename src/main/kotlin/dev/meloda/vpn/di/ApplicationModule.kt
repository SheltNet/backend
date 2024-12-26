package dev.meloda.vpn.di

import org.koin.dsl.module

val applicationModule = module {
    includes(
        networkClientModule,
        controllerModule,
        serviceModule,
        databaseModule
    )
}