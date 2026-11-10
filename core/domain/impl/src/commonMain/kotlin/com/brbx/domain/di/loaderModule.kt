package com.brbx.domain.di

import com.brbx.domain.loader.TrackLikesIdsLoader
import com.brbx.domain.loader.TrackLikesIdsLoaderImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val loaderModule = module {
    factoryOf(::TrackLikesIdsLoaderImpl) bind TrackLikesIdsLoader::class
}