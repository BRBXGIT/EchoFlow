package com.brbx.data.di

import com.brbx.data.datasource.ScAuthTokenSource
import com.brbx.data.datasource.ScScAuthTokenSourceImpl
import com.brbx.data.datasource.ScTrackLikesUrnsSource
import com.brbx.data.datasource.ScTrackLikesUrnsSourceImpl
import com.brbx.network.storage.ScAuthTokenStorage
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

internal val dataSourceModule = module {
    singleOf(::ScScAuthTokenSourceImpl) binds arrayOf(ScAuthTokenSource::class, ScAuthTokenStorage::class)
    singleOf(::ScTrackLikesUrnsSourceImpl) bind ScTrackLikesUrnsSource::class
}
