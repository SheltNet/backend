package dev.meloda.shelt.di

import dev.meloda.shelt.repository.*
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::InviteRepository)
    singleOf(::UserRepository)
    singleOf(::NodeRepository)
    singleOf(::SubscriptionsRepository)
    singleOf(::UserNodesRepository)
    singleOf(::InviteNodeRepository)
}
