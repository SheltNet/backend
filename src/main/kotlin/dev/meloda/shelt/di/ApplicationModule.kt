package dev.meloda.shelt.di

import org.koin.dsl.module

val applicationModule = module {
    includes(
        commonModule,
        validatorModule,
        networkModule,
        networkClientModule,
        databaseModule,
        repositoryModule,
        serviceModule,
        controllerModule,
    )
}
