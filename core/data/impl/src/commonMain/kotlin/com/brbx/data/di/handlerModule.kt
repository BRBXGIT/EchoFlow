package com.brbx.data.di

import com.brbx.data.handler.ScAuthCallbackHandler
import com.brbx.data.handler.ScAuthCallbackHandlerImpl
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.data.handler.NetworkResponseHandlerImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val handlerModule = module {
    factoryOf(::ScAuthCallbackHandlerImpl) bind ScAuthCallbackHandler::class
    singleOf(::NetworkResponseHandlerImpl) bind NetworkResponseHandler::class
}
