package dev.meloda.vpn.di

import dev.meloda.applicationDb
import org.jetbrains.exposed.sql.Database
import org.koin.dsl.module

val databaseModule = module {
    single<Database> { applicationDb }
}