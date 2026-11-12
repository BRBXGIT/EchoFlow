package com.brbx.player.view_model

import androidx.compose.runtime.Stable
import com.brbx.domain.model.enums.isPlaying
import com.brbx.feature_common.view_model.EchoFlowViewModel
import com.brbx.feature_common.view_model.injectDelegate
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiPlayerState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Stable
class PlayerViewModel : EchoFlowViewModel<UiPlayerState, PlayerIntent, Unit>(
    initialState = UiPlayerState(),
) {
    private val playbackController by injectDelegate<PlaybackController>()
    private val seekController by injectDelegate<SeekController>()
    private val modeController by injectDelegate<PlayerModeController>()
    private val trackActionController by injectDelegate<TrackActionController>()
    private val playerStateObserver by injectDelegate<PlayerStateObserver>()

    init {
        playerStateObserver
    }

    val currentTrack = state.distinctMap { it.currentTrack }

    val currentTrackUrn = state.distinctMap { it.currentTrack?.urn }

    val isCurrentTrackPlaying = state.distinctMap { it.currentTrack?.status?.isPlaying() }

    val controls = state.distinctMap { it.controls }

    val durationFormatted = state.distinctMap { it.progress?.durationFormatted.orEmpty() }

    val progress = state.distinctMap { it.progress }

    override fun dispatchIntent(intent: PlayerIntent) = when (intent) {
        is PlayerIntent.TogglePlaying -> playbackController(intent)
        is PlayerIntent.Seek -> seekController(intent)
        is PlayerIntent.Mode -> modeController(intent)
        is PlayerIntent.TrackAction -> trackActionController(intent)
    }

    private fun <T, R> Flow<T>.distinctMap(transform: suspend (value: T) -> R): Flow<R> =
        map(transform).distinctUntilChanged()
}