package com.brbx.player.view_model

import com.brbx.domain.model.LyricLine
import com.brbx.domain.model.TrackLyrics
import com.brbx.domain.model.common.onError
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.use_case.GetTrackLyricsUseCase
import com.brbx.feature_common.utils.suspendAsString
import com.brbx.feature_common.view_model.selectFlow
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.state
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiLyricLine
import com.brbx.player.model.UiTrackLyrics
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private const val LyricLineChangeMs = 350L

internal val NoActiveLineIndex = null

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
                reduceLyricsWithActiveLine(UiTrackLyrics.TrackNotSelected)
                return@collectLatest
            }
            if (state.lyricsState.isLyricsSheetVisible) {
                loadLyrics()
            } else reduceLyricsWithActiveLine(UiTrackLyrics.Loading)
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
            reduceLyricsWithActiveLine(UiTrackLyrics.Loading)
            getTrackLyricsUseCase(
                trackName = track.title,
                artistName = track.author.suspendAsString(),
                durationMs = state.progress.durationMs,
            ) onSuccess { domainLyrics ->
                val uiLyrics = domainLyrics.toUi()
                val activeIndex = if (uiLyrics is UiTrackLyrics.Synced) {
                    uiLyrics.lines.findActiveLineIndex(state.progress.effectivePositionMs)
                } else NoActiveLineIndex
                reduceLyricsWithActiveLine(uiLyrics, activeIndex)
                if (uiLyrics is UiTrackLyrics.Synced) {
                    observeCurrentLine(uiLyrics.lines)
                }
            } onError {
                reduceLyricsWithActiveLine(UiTrackLyrics.Error)
            }
        }
    }

    private fun observeCurrentLine(lines: ImmutableList<UiLyricLine>) {
        syncJob?.cancel()
        syncJob = launchAction(dispatcherDefault) {
            selectFlow { it.progress.effectivePositionMs }
                .map { position -> lines.findActiveLineIndex(position) }
                .distinctUntilChanged()
                .collect { activeIndex ->
                    reduceLyrics { copy(currentLineIndex = activeIndex) }
                }
        }
    }

    private fun reduceLyricsWithActiveLine(
        lyrics: UiTrackLyrics,
        activeIndex: Int? = NoActiveLineIndex,
    ) = reduceLyrics { copy(lyrics = lyrics, currentLineIndex = activeIndex) }

    private fun List<UiLyricLine>.findActiveLineIndex(positionMs: Long): Int =
        indexOfLast { positionMs >= it.startTimeMs - LyricLineChangeMs }

    private fun TrackLyrics.toUi() =
        when (this) {
            TrackLyrics.Instrumental -> UiTrackLyrics.Instrumental
            TrackLyrics.NotFound -> UiTrackLyrics.NotFound
            is TrackLyrics.Plain -> UiTrackLyrics.Plain(text)
            is TrackLyrics.Synced -> UiTrackLyrics.Synced(
                lines = lines.map { it.toUi() }.toPersistentList(),
            )
        }

    private fun LyricLine.toUi() =
        UiLyricLine(
            startTimeMs = startTimeMs,
            endTimeMs = endTimeMs,
            text = text,
        )
}