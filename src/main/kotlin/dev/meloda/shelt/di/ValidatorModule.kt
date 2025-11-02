package dev.meloda.shelt.di

import dev.meloda.shelt.validator.DatabaseValidator
import dev.meloda.shelt.validator.InviteValidator
import dev.meloda.shelt.validator.NodeValidator
import dev.meloda.shelt.validator.UserValidator
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val validatorModule = module {
    singleOf(::InviteValidator)
    singleOf(::NodeValidator)
    singleOf(::UserValidator)
    singleOf(::DatabaseValidator)
}
