package com.brbx.echoflow.di

import com.brbx.data.service.MediaServiceIntentProvider
import com.brbx.echoflow.MediaServiceIntentProviderImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val serviceModule = module {
    factoryOf(::MediaServiceIntentProviderImpl) bind MediaServiceIntentProvider::class
}