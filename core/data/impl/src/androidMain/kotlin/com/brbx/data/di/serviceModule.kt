package com.brbx.data.di

import com.brbx.data.service.MediaServiceIntentProvider
import com.brbx.data.service.MediaServiceIntentProviderImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val serviceModule = module {
    factoryOf(::MediaServiceIntentProviderImpl) bind MediaServiceIntentProvider::class
}