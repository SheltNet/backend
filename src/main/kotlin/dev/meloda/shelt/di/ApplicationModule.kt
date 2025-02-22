package dev.meloda.shelt.di

import dev.meloda.shelt.common.EventManager
import dev.meloda.shelt.common.TaskManager
import org.koin.core.module.dsl.singleOf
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

    singleOf(::EventManager)
    singleOf(::TaskManager)
}
