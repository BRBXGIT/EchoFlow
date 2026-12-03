package com.brbx.data.di

import com.brbx.data.datasource.AuthTokenSource
import com.brbx.data.datasource.ScAuthTokenSourceImpl
import com.brbx.data.datasource.TrackLikesUrnsSource
import com.brbx.data.datasource.TrackLikesUrnsSourceImpl
import com.brbx.network.storage.ScAuthTokenStorage
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

internal val dataSourceModule = module {
    singleOf(::ScAuthTokenSourceImpl) binds arrayOf(AuthTokenSource::class, ScAuthTokenStorage::class)
    singleOf(::TrackLikesUrnsSourceImpl) bind TrackLikesUrnsSource::class
}
