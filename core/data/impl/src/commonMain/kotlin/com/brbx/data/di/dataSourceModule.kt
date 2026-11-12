package com.brbx.data.di

import com.brbx.data.datasource.AuthTokenSource
import com.brbx.data.datasource.AuthTokenSourceImpl
import com.brbx.data.datasource.TrackLikesUrnsSource
import com.brbx.data.datasource.TrackLikesUrnsSourceImpl
import com.brbx.network.storage.AuthTokenStorage
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.binds
import org.koin.dsl.module

internal val dataSourceModule = module {
    singleOf(::AuthTokenSourceImpl) binds arrayOf(AuthTokenSource::class, AuthTokenStorage::class)
    singleOf(::TrackLikesUrnsSourceImpl) binds arrayOf(AuthTokenSource::class, TrackLikesUrnsSource::class)
}
