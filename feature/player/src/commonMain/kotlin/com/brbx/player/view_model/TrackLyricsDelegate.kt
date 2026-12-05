package com.brbx.player.view_model

import com.brbx.domain.model.TrackLyrics
import com.brbx.domain.model.common.onError
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.use_case.GetTrackLyricsUseCase
import com.brbx.feature_common.utils.suspendAsString
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiTrackLyrics
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher

internal interface TrackLyricsDelegate : PlayerIntentDelegate<PlayerIntent.Lyrics>

internal class TrackLyricsDelegateImpl(
    override val mviScope: PlayerMviScope,
    private val getTrackLyricsUseCase: GetTrackLyricsUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : TrackLyricsDelegate {

    private var tryLoad = false

    override fun invoke(intent: PlayerIntent.Lyrics) {
        when (intent) {
            PlayerIntent.Lyrics.RetryLoad -> loadLyrics()
            PlayerIntent.Lyrics.ToggleSheetVisibility -> toggleSheet()
        }
    }

    private fun toggleSheet() {
        reduceLyrics { copy(isLyricsSheetVisible = !isLyricsSheetVisible) }
        if (!tryLoad) loadLyrics()
    }

    private fun loadLyrics() = state.currentTrack?.let { track ->
        tryLoad = true
        launchAction(dispatcherDefault) {
            reduceLyrics { copy(isLoading = true, isError = false) }
            getTrackLyricsUseCase(
                trackName = track.title,
                artistName = track.author.suspendAsString(),
                duration = state.progress.durationMs,
            ) onSuccess { lyrics ->
                reduceLyrics { copy(lyrics = lyrics.toUi()) }
            } onError {
                reduceLyrics { copy(isError = true) }
            }
            reduceLyrics { copy(isLoading = false) }
        }
    }

    private fun TrackLyrics.toUi() =
        when (this) {
            TrackLyrics.Instrumental -> UiTrackLyrics.Instrumental
            TrackLyrics.NotFound -> UiTrackLyrics.NotFound
            is TrackLyrics.Plain -> UiTrackLyrics.Plain(text)
            is TrackLyrics.Synced -> UiTrackLyrics.Synced(
                lines = lines.map { it.text }.toPersistentList(),
                current = lines.first().text,
            )
        }
}