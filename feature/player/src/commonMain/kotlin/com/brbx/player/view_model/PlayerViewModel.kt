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
    private val controlsController by injectDelegate<ControlsController>()
    private val playerStateObserver by injectDelegate<PlayerStateObserver>()
    private val commentsObserver by injectDelegate<CommentsDelegate>()

    init {
        playerStateObserver
        commentsObserver
    }

    val currentTrack = state.distinctMap { it.currentTrack }
    val currentTrackUrn = state.distinctMap { it.currentTrack?.urn }
    val isCurrentTrackPlaying = state.distinctMap { it.currentTrack?.status?.isPlaying() == true }
    val controls = state.distinctMap { it.controls }
    val progress = state.distinctMap { it.progress }
    val durationFormatted = state.distinctMap { it.progress.durationFormatted }
    val comments = state.distinctMap { it.comments }
    val activeComment = state.distinctMap { it.comments.activeComment }

    override fun dispatchIntent(intent: PlayerIntent) =
        when (intent) {
            is PlayerIntent.TogglePlayback -> playbackController(intent)
            is PlayerIntent.Seek -> seekController(intent)
            is PlayerIntent.Controls -> controlsController(intent)
        }

    private fun <T, R> Flow<T>.distinctMap(transform: suspend (value: T) -> R): Flow<R> =
        map(transform).distinctUntilChanged()
}