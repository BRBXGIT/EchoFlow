package com.brbx.network.di

import com.brbx.network.client.LrclibApiClientProvider
import com.brbx.network.client.LrclibApiClientProviderImpl
import com.brbx.network.client.ScApiClientProvider
import com.brbx.network.client.ScApiClientProviderImpl
import com.brbx.network.client.ScAuthApiClientProvider
import com.brbx.network.client.ScAuthApiClientProviderImpl
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val apiClientModule = module {
    singleOf(::ScAuthApiClientProviderImpl) bind ScAuthApiClientProvider::class
    singleOf(::ScApiClientProviderImpl) bind ScApiClientProvider::class
    singleOf(::LrclibApiClientProviderImpl) bind LrclibApiClientProvider::class
}