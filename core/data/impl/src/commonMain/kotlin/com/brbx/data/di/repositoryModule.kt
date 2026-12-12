package com.brbx.data.di

import com.brbx.data.repository.LrclibRepository
import com.brbx.data.repository.LrclibRepositoryImpl
import com.brbx.data.repository.ScAuthRepository
import com.brbx.data.repository.ScAuthRepositoryImpl
import com.brbx.data.repository.ScTrackCommentsRepository
import com.brbx.data.repository.ScTrackCommentsRepositoryImpl
import com.brbx.data.repository.ScTrackLikesRepository
import com.brbx.data.repository.ScTrackLikesRepositoryImpl
import com.brbx.data.repository.ScUserFeedRepository
import com.brbx.data.repository.ScUserFeedRepositoryImpl
import com.brbx.data.repository.ScUserHistoryRepository
import com.brbx.data.repository.ScUserHistoryRepositoryImpl
import com.brbx.data.repository.ScUserProfileRepository
import com.brbx.data.repository.ScUserProfileRepositoryImpl
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val repositoryModule = module {
    singleOf(::ScAuthRepositoryImpl) bind ScAuthRepository::class
    singleOf(::ScUserHistoryRepositoryImpl) bind ScUserHistoryRepository::class
    singleOf(::ScUserFeedRepositoryImpl) bind ScUserFeedRepository::class
    singleOf(::ScTrackLikesRepositoryImpl) bind ScTrackLikesRepository::class
    singleOf(::ScTrackCommentsRepositoryImpl) bind ScTrackCommentsRepository::class
    singleOf(::ScUserProfileRepositoryImpl) bind ScUserProfileRepository::class
    singleOf(::LrclibRepositoryImpl) bind LrclibRepository::class
}
