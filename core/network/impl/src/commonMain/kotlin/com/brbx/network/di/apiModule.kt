package com.brbx.network.di

import com.brbx.network.api.LrclibApi
import com.brbx.network.api.LrclibApiImpl
import com.brbx.network.api.ScAuthApi
import com.brbx.network.api.ScAuthApiImpl
import com.brbx.network.api.ScTrackLikesApi
import com.brbx.network.api.ScTrackLikesApiImpl
import com.brbx.network.api.ScTrackApi
import com.brbx.network.api.ScTrackApiImpl
import com.brbx.network.api.ScTrackCommentsApi
import com.brbx.network.api.ScTrackCommentsApiImpl
import com.brbx.network.api.ScUserFeedApi
import com.brbx.network.api.ScUserFeedApiImpl
import com.brbx.network.api.ScUserHistoryApi
import com.brbx.network.api.ScUserHistoryApiImpl
import com.brbx.network.api.ScUserProfileApi
import com.brbx.network.api.ScUserProfileApiImpl
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val apiModule = module {
    singleOf(::ScAuthApiImpl) bind ScAuthApi::class
    singleOf(::ScUserHistoryApiImpl) bind ScUserHistoryApi::class
    singleOf(::ScUserFeedApiImpl) bind ScUserFeedApi::class
    singleOf(::ScTrackApiImpl) bind ScTrackApi::class
    singleOf(::ScTrackLikesApiImpl) bind ScTrackLikesApi::class
    singleOf(::ScTrackCommentsApiImpl) bind ScTrackCommentsApi::class
    singleOf(::LrclibApiImpl) bind LrclibApi::class
    singleOf(::ScUserProfileApiImpl) bind ScUserProfileApi::class
}