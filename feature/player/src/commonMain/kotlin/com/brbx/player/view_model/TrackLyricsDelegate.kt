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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal interface TrackLyricsDelegate : PlayerIntentDelegate<PlayerIntent.Lyrics>

internal class TrackLyricsDelegateImpl(
    override val mviScope: PlayerMviScope,
    private val getTrackLyricsUseCase: GetTrackLyricsUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : TrackLyricsDelegate {

    private var triedLoad = false
    private var loadJob: Job? = null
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
            loadJob?.cancel()
            syncJob?.cancel()
            triedLoad = false
            if (trackUrn == null) {
                reduceLyrics { copy(lyrics = UiTrackLyrics.TrackNotSelected) }
                return@collectLatest
            }
            if (state.lyricsState.isLyricsSheetVisible) {
                loadLyrics()
            } else {
                reduceLyrics { copy(lyrics = UiTrackLyrics.Loading) }
            }
        }
    }

    private fun toggleSheet() {
        val nextVisible = !state.lyricsState.isLyricsSheetVisible
        reduceLyrics { copy(isLyricsSheetVisible = nextVisible) }
        if (nextVisible && !triedLoad) loadLyrics()
    }

    private fun loadLyrics() {
        val track = state.currentTrack ?: return
        loadJob?.cancel()
        syncJob?.cancel()
        triedLoad = true
        loadJob = launchAction(dispatcherDefault) {
            reduceLyrics { copy(lyrics = UiTrackLyrics.Loading) }
            getTrackLyricsUseCase(
                trackName = track.title,
                artistName = track.author.suspendAsString(),
                durationMs = state.progress.durationMs,
            ) onSuccess { domainLyrics ->
                val uiLyrics = domainLyrics.toUi(currentPositionMs = state.progress.effectivePositionMs)
                reduceLyrics { copy(lyrics = uiLyrics) }
                if (uiLyrics is UiTrackLyrics.Synced) {
                    observeCurrentLine(uiLyrics)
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
                .map { position -> lyrics.lines.indexOfLast { position >= it.startTimeMs } }
                .distinctUntilChanged()
                .collect { activeIndex ->
                    reduceLyrics {
                        copy(lyrics = lyrics.copy(currentLineIndex = activeIndex))
                    }
                }
        }
    }

    private fun TrackLyrics.toUi(currentPositionMs: Long) =
        when (this) {
            TrackLyrics.Instrumental -> UiTrackLyrics.Instrumental
            TrackLyrics.NotFound -> UiTrackLyrics.NotFound
            is TrackLyrics.Plain -> UiTrackLyrics.Plain(text)
            is TrackLyrics.Synced -> {
                val uiLines = lines.map { it.toUi() }.toPersistentList()
                UiTrackLyrics.Synced(
                    lines = uiLines,
                    currentLineIndex = uiLines.indexOfLast { currentPositionMs >= it.startTimeMs },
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