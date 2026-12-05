package com.brbx.player.view_model

import com.brbx.domain.model.common.onError
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.use_case.GetTrackLyricsUseCase
import com.brbx.feature_common.utils.suspendAsString
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.PlayerIntent
import kotlinx.coroutines.CoroutineDispatcher

internal interface TrackLyricsLoader : PlayerIntentDelegate<PlayerIntent.LoadLyrics>

internal class TrackLyricsLoaderImpl(
    override val mviScope: PlayerMviScope,
    private val getTrackLyricsUseCase: GetTrackLyricsUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : TrackLyricsLoader {
    override fun invoke(intent: PlayerIntent.LoadLyrics) {
        loadLyrics()
    }

    private fun loadLyrics() = state.currentTrack?.let { track ->
        launchAction(dispatcherDefault) {
            reduceLyrics { copy(isLoading = true, isError = false) }
            getTrackLyricsUseCase(
                trackName = track.title,
                artistName = track.author.suspendAsString(),
                duration = state.progress.durationMs,
            ) onSuccess { lyrics ->
                reduceLyrics { copy(lyrics = lyrics) }
            } onError {
                reduceLyrics { copy(isError = true) }
            }
            reduceLyrics { copy(isLoading = false) }
        }
    }
}