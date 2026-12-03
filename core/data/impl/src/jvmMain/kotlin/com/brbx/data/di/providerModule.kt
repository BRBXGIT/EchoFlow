package com.brbx.data.di

import com.brbx.core_common.dispatchers.getIoDispatcher
import com.brbx.data.provider.PlayerProvider
import com.brbx.data.provider.PlayerProviderImpl
import org.koin.dsl.module

internal val providerModule = module {
    single<PlayerProvider> {
        PlayerProviderImpl(
            dispatcherIo = getIoDispatcher(),
        )
    }
}
