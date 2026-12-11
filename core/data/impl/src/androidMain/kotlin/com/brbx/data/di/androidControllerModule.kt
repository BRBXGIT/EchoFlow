package com.brbx.data.di

import com.brbx.core_common.dispatchers.getMainImmediateDispatcher
import com.brbx.data.controller.AndroidPlayerController
import com.brbx.data.controller.PlayerController
import com.brbx.data.controller.PlayerSessionConnection
import org.koin.android.ext.koin.androidContext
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
