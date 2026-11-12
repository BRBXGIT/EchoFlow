package com.brbx.data.di

import com.brbx.data.fetcher.TrackLikesUrnsFetcher
import com.brbx.data.fetcher.TrackLikesUrnsFetcherImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val fetcherModule = module {
    factoryOf(::TrackLikesUrnsFetcherImpl) bind TrackLikesUrnsFetcher::class
}