package com.brbx.data.di

import com.brbx.data.loader.TrackLikesUrnsLoader
import com.brbx.data.loader.TrackLikesUrnsLoaderImpl
import com.brbx.data.loader.TrackStreamsLoader
import com.brbx.data.loader.TrackStreamsLoaderImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val loaderModule = module {
    singleOf(::TrackStreamsLoaderImpl) bind TrackStreamsLoader::class
    factoryOf(::TrackLikesUrnsLoaderImpl) bind TrackLikesUrnsLoader::class
}