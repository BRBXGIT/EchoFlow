package com.brbx.player.view_model

import com.brbx.domain.model.LyricLine
import com.brbx.domain.model.TrackLyrics
import com.brbx.domain.model.common.onError
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.use_case.GetTrackLyricsUseCase
import com.brbx.feature_common.utils.suspendAsString
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiLyricLine
import com.brbx.player.model.UiTrackLyrics
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest

internal interface TrackLyricsDelegate : PlayerIntentDelegate<PlayerIntent.Lyrics>

internal class TrackLyricsDelegateImpl(
    override val mviScope: PlayerMviScope,
    private val getTrackLyricsUseCase: GetTrackLyricsUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : TrackLyricsDelegate {

    private var triedLoad = false
    private var syncJob: Job? = null

    init {
        observeTrackChanges()
    }

    override fun invoke(intent: PlayerIntent.Lyrics) {
        when (intent) {
            PlayerIntent.Lyrics.RetryLoad -> loadLyrics()
            PlayerIntent.Lyrics.ToggleSheetVisibility -> toggleSheet()
        }
    }

    private fun observeTrackChanges() = launchAction(dispatcherDefault) {
        stateFlowMappedByUrn().collectLatest { trackUrn ->
            syncJob?.cancel()
            triedLoad = false
            if (trackUrn == null) {
                reduceLyrics { copy(lyrics = UiTrackLyrics.Loading) }
                return@collectLatest
            }
            reduceLyrics { copy(lyrics = UiTrackLyrics.Loading) }
            if (state.lyricsState.isLyricsSheetVisible) {
                loadLyrics()
            }
        }
    }

    private fun toggleSheet() {
        reduceLyrics { copy(isLyricsSheetVisible = !isLyricsSheetVisible) }
        if (!triedLoad) loadLyrics()
    }

    private fun loadLyrics() = state.currentTrack?.let { track ->
        triedLoad = true
        launchAction(dispatcherDefault) {
            reduceLyrics { copy(lyrics = UiTrackLyrics.Loading) }
            getTrackLyricsUseCase(
                trackName = track.title,
                artistName = track.author.suspendAsString(),
                duration = state.progress.durationMs,
            ) onSuccess { domainLyrics ->
                reduceLyrics { copy(lyrics = domainLyrics.toUi()) }
                val lyrics = state.lyricsState.lyrics
                if (lyrics is UiTrackLyrics.Synced) {
                    observeCurrentLine(lyrics)
                }
            } onError {
                reduceLyrics { copy(lyrics = UiTrackLyrics.Error) }
            }
        }
    }

    private fun observeCurrentLine(lyrics: UiTrackLyrics.Synced) {
        syncJob?.cancel()
        syncJob = launchAction(dispatcherDefault) {
            selectFlow { it.progress.effectivePositionMs }
                .collectLatest { position ->
                    reduceLyrics {
                        val activeLine = lyrics.lines.findLast { position >= it.startTimeMs }
                        if (activeLine != lyrics.currentLine) {
                            copy(lyrics = lyrics.copy(currentLine = activeLine))
                        } else {
                            this
                        }
                    }
                }
        }
    }

    private fun TrackLyrics.toUi() =
        when (this) {
            TrackLyrics.Instrumental -> UiTrackLyrics.Instrumental
            TrackLyrics.NotFound -> UiTrackLyrics.NotFound
            is TrackLyrics.Plain -> UiTrackLyrics.Plain(text)
            is TrackLyrics.Synced -> {
                val uiLines = lines.map { it.toUi() }.toPersistentList()
                UiTrackLyrics.Synced(
                    lines = uiLines,
                    currentLine = uiLines.firstOrNull()
                )
            }
        }

    private fun LyricLine.toUi() =
        UiLyricLine(
            startTimeMs = startTimeMs,
            endTimeMs = endTimeMs,
            text = text,
        )
}