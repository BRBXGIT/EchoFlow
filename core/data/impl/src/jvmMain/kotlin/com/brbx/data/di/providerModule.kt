package com.brbx.data.di

import com.brbx.data.provider.PlayerProvider
import com.brbx.data.provider.PlayerProviderImpl
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import uk.co.caprica.vlcj.player.base.MediaPlayer

internal val providerModule = module {
    singleOf(::PlayerProviderImpl) bind PlayerProvider::class
    single<MediaPlayer> {
        get<PlayerProvider>().getPlayer()
    }
}
