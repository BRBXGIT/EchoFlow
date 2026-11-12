package com.brbx.domain.di

import com.brbx.domain.use_case.AddToPlaybackQueueUseCase
import com.brbx.domain.use_case.AddToPlaybackQueueUseCaseImpl
import com.brbx.domain.use_case.AuthenticateUserUseCase
import com.brbx.domain.use_case.AuthenticateUserUseCaseImpl
import com.brbx.domain.use_case.GetDailyMixUseCase
import com.brbx.domain.use_case.GetDailyMixUseCaseImpl
import com.brbx.domain.use_case.GetUserAuthStateUseCase
import com.brbx.domain.use_case.GetUserAuthStateUseCaseImpl
import com.brbx.domain.use_case.GetUserRecentlyTracksUseCase
import com.brbx.domain.use_case.GetUserRecentlyTracksUseCaseImpl
import com.brbx.domain.use_case.GetPlayerStateUseCase
import com.brbx.domain.use_case.GetPlayerStateUseCaseImpl
import com.brbx.domain.use_case.FetchTrackLikesUrnsUseCase
import com.brbx.domain.use_case.FetchTrackLikesUrnsUseCaseImpl
import com.brbx.domain.use_case.SeekToPositionUseCase
import com.brbx.domain.use_case.SeekToPositionUseCaseImpl
import com.brbx.domain.use_case.SetPlaybackQueueUseCase
import com.brbx.domain.use_case.SetPlaybackQueueUseCaseImpl
import com.brbx.domain.use_case.SkipToNextTrackUseCase
import com.brbx.domain.use_case.SkipToNextTrackUseCaseImpl
import com.brbx.domain.use_case.SkipToPreviousTrackUseCase
import com.brbx.domain.use_case.SkipToPreviousTrackUseCaseImpl
import com.brbx.domain.use_case.TogglePlaybackUseCase
import com.brbx.domain.use_case.TogglePlaybackUseCaseImpl
import com.brbx.domain.use_case.ToggleRepeatModeUseCase
import com.brbx.domain.use_case.ToggleRepeatModeUseCaseImpl
import com.brbx.domain.use_case.ToggleTrackLikeUseCase
import com.brbx.domain.use_case.ToggleTrackLikeUseCaseImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val useCaseModule = module {
    singleOf(::GetUserAuthStateUseCaseImpl) bind GetUserAuthStateUseCase::class
    factoryOf(::AuthenticateUserUseCaseImpl) bind AuthenticateUserUseCase::class
    singleOf(::GetUserRecentlyTracksUseCaseImpl) bind GetUserRecentlyTracksUseCase::class
    singleOf(::GetDailyMixUseCaseImpl) bind GetDailyMixUseCase::class
    singleOf(::GetPlayerStateUseCaseImpl) bind GetPlayerStateUseCase::class
    singleOf(::SeekToPositionUseCaseImpl) bind SeekToPositionUseCase::class
    singleOf(::SetPlaybackQueueUseCaseImpl) bind SetPlaybackQueueUseCase::class
    singleOf(::SkipToNextTrackUseCaseImpl) bind SkipToNextTrackUseCase::class
    singleOf(::SkipToPreviousTrackUseCaseImpl) bind SkipToPreviousTrackUseCase::class
    singleOf(::AddToPlaybackQueueUseCaseImpl) bind AddToPlaybackQueueUseCase::class
    singleOf(::TogglePlaybackUseCaseImpl) bind TogglePlaybackUseCase::class
    singleOf(::ToggleRepeatModeUseCaseImpl) bind ToggleRepeatModeUseCase::class
    singleOf(::FetchTrackLikesUrnsUseCaseImpl) bind FetchTrackLikesUrnsUseCase::class
    singleOf(::ToggleTrackLikeUseCaseImpl) bind ToggleTrackLikeUseCase::class
}

