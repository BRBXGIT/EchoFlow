package com.brbx.data.di

import com.brbx.core_common.dispatchers.getMainImmediateDispatcher
import com.brbx.data.controller.AndroidPlayerController
import com.brbx.data.controller.PlayerController
import com.brbx.data.controller.PlayerSessionConnection
import com.brbx.data.factory.PlayerFactory
import com.brbx.data.factory.PlayerFactoryImpl
import com.brbx.data.service.MediaServiceIntentProvider
import com.brbx.data.service.MediaServiceIntentProviderImpl
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

internal val androidControllerModule = module {
    single {
        AndroidPlayerController(
            context = androidContext(),
            dispatcherMainImmediate = getMainImmediateDispatcher(),
        )
    } binds arrayOf(PlayerController::class, PlayerSessionConnection::class)
}
