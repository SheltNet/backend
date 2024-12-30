package dev.meloda.shelt.di

import org.koin.dsl.module

val applicationModule = module {
    includes(
        networkClientModule,
        controllerModule,
        serviceModule,
        databaseModule
    )
}