package dev.meloda.shelt.di

import dev.meloda.shelt.applicationDb
import org.jetbrains.exposed.sql.Database
import org.koin.dsl.module

val databaseModule = module {
    single<Database> { applicationDb }
}