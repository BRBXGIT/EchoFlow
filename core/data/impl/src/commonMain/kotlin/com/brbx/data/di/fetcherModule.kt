package com.brbx.data.di

import com.brbx.data.fetcher.ScTrackLikesUrnsFetcher
import com.brbx.data.fetcher.ScTrackLikesUrnsFetcherImpl
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val fetcherModule = module {
    singleOf(::ScTrackLikesUrnsFetcherImpl) bind ScTrackLikesUrnsFetcher::class
}