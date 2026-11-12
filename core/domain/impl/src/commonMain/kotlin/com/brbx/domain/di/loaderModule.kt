package com.brbx.domain.di

import com.brbx.domain.loader.TrackLikesUrnsLoader
import com.brbx.domain.loader.TrackLikesUrnsLoaderImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val loaderModule = module {
    factoryOf(::TrackLikesUrnsLoaderImpl) bind TrackLikesUrnsLoader::class
}