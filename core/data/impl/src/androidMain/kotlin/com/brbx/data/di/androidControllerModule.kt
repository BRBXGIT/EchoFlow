package com.brbx.data.di

import androidx.media3.exoplayer.ExoPlayer
import com.brbx.core_common.dispatchers.getIoDispatcher
import com.brbx.core_common.dispatchers.getMainImmediateDispatcher
import com.brbx.data.controller.AndroidPlayerController
import com.brbx.data.controller.MediaServiceIntentProvider
import com.brbx.data.controller.MediaServiceIntentProviderImpl
import com.brbx.data.controller.PlayerController
import com.brbx.data.provider.PlayerProvider
import com.brbx.data.provider.PlayerProviderImpl
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val androidControllerModule = module {
    single<PlayerProvider> {
        PlayerProviderImpl(
            tokensSource = get(),
            streamsLoader = get(),
            dispatcherIo = getIoDispatcher(),
            context = androidContext(),
        )
    }
    single<ExoPlayer> {
        get<PlayerProvider>().getPlayer()
    }
    single<PlayerController> {
        AndroidPlayerController(
            context = androidContext(),
            player = get(),
            playerProvider = get(),
            authRepository = get(),
            dispatcherMainImmediate = getMainImmediateDispatcher(),
            dispatcherIo = getIoDispatcher(),
        )
    }
    factoryOf(::MediaServiceIntentProviderImpl) bind MediaServiceIntentProvider::class
}
