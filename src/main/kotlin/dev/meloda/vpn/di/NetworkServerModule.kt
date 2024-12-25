package dev.meloda.vpn.di

import com.squareup.moshi.Moshi
import dev.meloda.vpn.common.ArrayListJsonAdapter
import dev.meloda.vpn.common.MoshiConverter
import org.koin.dsl.module

val networkServerModule = module {
    single<MoshiConverter> {
        MoshiConverter(moshi = Moshi.Builder().add(ArrayListJsonAdapter).build())
    }
}