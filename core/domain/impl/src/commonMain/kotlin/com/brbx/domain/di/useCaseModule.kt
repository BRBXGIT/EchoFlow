package com.brbx.domain.di

import com.brbx.domain.use_case.AddToPlaybackQueueUseCase
import com.brbx.domain.use_case.AddToPlaybackQueueUseCaseImpl
import com.brbx.domain.use_case.AuthenticateUserUseCase
import com.brbx.domain.use_case.AuthenticateUserUseCaseImpl
import com.brbx.domain.use_case.GetDailyMixUseCase
import com.brbx.domain.use_case.GetDailyMixUseCaseImpl
import com.brbx.domain.use_case.PostCommentForTrackUseCase
import com.brbx.domain.use_case.PostCommentForTrackUseCaseImpl
import com.brbx.domain.use_case.GetTrackCommentsUseCase
import com.brbx.domain.use_case.GetTrackCommentsUseCaseImpl
import com.brbx.domain.use_case.GetPlayerStateUseCase
import com.brbx.domain.use_case.GetPlayerStateUseCaseImpl
import com.brbx.domain.use_case.GetTrackLyricsUseCase
import com.brbx.domain.use_case.GetTrackLyricsUseCaseImpl
import com.brbx.domain.use_case.GetUserAuthStateUseCase
import com.brbx.domain.use_case.GetUserAuthStateUseCaseImpl
import com.brbx.domain.use_case.GetUserProfileUseCase
import com.brbx.domain.use_case.GetUserProfileUseCaseImpl
import com.brbx.domain.use_case.GetUserRecentlyTracksUseCase
import com.brbx.domain.use_case.GetUserRecentlyTracksUseCaseImpl
import com.brbx.domain.use_case.IsTrackLikedUseCase
import com.brbx.domain.use_case.IsTrackLikedUseCaseImpl
import com.brbx.domain.use_case.MovePlaybackQueueItemUseCase
import com.brbx.domain.use_case.MovePlaybackQueueItemUseCaseImpl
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
import com.brbx.domain.use_case.ToggleShuffleModeUseCase
import com.brbx.domain.use_case.ToggleShuffleModeUseCaseImpl
import com.brbx.domain.use_case.ToggleTrackLikeUseCase
import com.brbx.domain.use_case.ToggleTrackLikeUseCaseImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val useCaseModule = module {
    singleOf(::GetDailyMixUseCaseImpl) bind GetDailyMixUseCase::class
    factoryOf(::GetUserAuthStateUseCaseImpl) bind GetUserAuthStateUseCase::class
    factoryOf(::AuthenticateUserUseCaseImpl) bind AuthenticateUserUseCase::class
    factoryOf(::GetUserProfileUseCaseImpl) bind GetUserProfileUseCase::class
    factoryOf(::GetUserRecentlyTracksUseCaseImpl) bind GetUserRecentlyTracksUseCase::class
    factoryOf(::GetPlayerStateUseCaseImpl) bind GetPlayerStateUseCase::class
    factoryOf(::SeekToPositionUseCaseImpl) bind SeekToPositionUseCase::class
    factoryOf(::SetPlaybackQueueUseCaseImpl) bind SetPlaybackQueueUseCase::class
    factoryOf(::SkipToNextTrackUseCaseImpl) bind SkipToNextTrackUseCase::class
    factoryOf(::SkipToPreviousTrackUseCaseImpl) bind SkipToPreviousTrackUseCase::class
    factoryOf(::AddToPlaybackQueueUseCaseImpl) bind AddToPlaybackQueueUseCase::class
    factoryOf(::MovePlaybackQueueItemUseCaseImpl) bind MovePlaybackQueueItemUseCase::class
    factoryOf(::TogglePlaybackUseCaseImpl) bind TogglePlaybackUseCase::class
    factoryOf(::ToggleRepeatModeUseCaseImpl) bind ToggleRepeatModeUseCase::class
    factoryOf(::ToggleTrackLikeUseCaseImpl) bind ToggleTrackLikeUseCase::class
    factoryOf(::IsTrackLikedUseCaseImpl) bind IsTrackLikedUseCase::class
    factoryOf(::ToggleShuffleModeUseCaseImpl) bind ToggleShuffleModeUseCase::class
    factoryOf(::GetTrackCommentsUseCaseImpl) bind GetTrackCommentsUseCase::class
    factoryOf(::PostCommentForTrackUseCaseImpl) bind PostCommentForTrackUseCase::class
    factoryOf(::GetTrackLyricsUseCaseImpl) bind GetTrackLyricsUseCase::class
}

