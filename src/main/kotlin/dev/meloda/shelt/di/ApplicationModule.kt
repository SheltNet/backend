package dev.meloda.shelt.di

import org.koin.dsl.module

val applicationModule = module {
    includes(
        validatorModule,
        networkModule,
        networkClientModule,
        controllerModule,
        serviceModule,
        databaseModule
    )
}