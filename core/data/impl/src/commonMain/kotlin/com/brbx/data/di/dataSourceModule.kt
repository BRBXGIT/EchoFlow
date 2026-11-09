package com.brbx.data.di

import com.brbx.data.datasource.AuthTokenSource
import com.brbx.data.datasource.AuthTokenSourceImpl
import com.brbx.data.datasource.TrackLikesIdsSource
import com.brbx.data.datasource.TrackLikesIdsSourceImpl
import com.brbx.network.storage.AuthTokenStorage
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.binds
import org.koin.dsl.module

internal val dataSourceModule = module {
    singleOf(::AuthTokenSourceImpl) binds arrayOf(AuthTokenSource::class, AuthTokenStorage::class)
    singleOf(::TrackLikesIdsSourceImpl) binds arrayOf(AuthTokenSource::class, TrackLikesIdsSource::class)
}
