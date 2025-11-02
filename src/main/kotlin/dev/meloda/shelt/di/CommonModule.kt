package dev.meloda.shelt.di

import dev.meloda.shelt.common.EventManager
import dev.meloda.shelt.common.NodeDeployManager
import dev.meloda.shelt.common.NodeStatusManager
import dev.meloda.shelt.common.StatsManager
import dev.meloda.shelt.common.UserExpirationNotifier
import dev.meloda.shelt.common.UserStatusManager
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val commonModule = module {
    singleOf(::EventManager)
    singleOf(::UserExpirationNotifier)
    singleOf(::NodeDeployManager)
    singleOf(::StatsManager)
    singleOf(::NodeStatusManager)
    singleOf(::UserStatusManager)
}
