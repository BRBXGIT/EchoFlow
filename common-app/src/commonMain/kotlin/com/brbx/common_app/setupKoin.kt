package com.brbx.common_app

import coil3.ImageLoader
import coil3.SingletonImageLoader
import com.brbx.common_app.di.commonAppModule
import com.brbx.core_common.coreCommonModule
import com.brbx.data.di.dataModule
import com.brbx.domain.di.domainModule
import com.brbx.home.di.homeModule
import com.brbx.local_server.localServerModule
import com.brbx.network.di.networkModule
import com.brbx.onboarding.di.onboardingModule
import com.brbx.player.di.playerModule
import com.brbx.playlist.di.playlistModule
import com.brbx.preferences.preferencesModule
import com.brbx.search.di.searchModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin

fun setupKoin(
    block: KoinApplication.() -> Unit = {},
) {
    val koinApp = startKoin {
        block()
        modules(
            coreCommonModule,
            dataModule,
            domainModule,
            networkModule,
            localServerModule,
            preferencesModule,
            onboardingModule,
            homeModule,
            searchModule,
            playlistModule,
            playerModule,
            commonAppModule,
        )
    }
    SingletonImageLoader.setSafe { _ ->
        koinApp.koin.get<ImageLoader>()
    }
}