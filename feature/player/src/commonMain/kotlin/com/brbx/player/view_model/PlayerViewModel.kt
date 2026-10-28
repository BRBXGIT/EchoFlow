package com.brbx.player.view_model

import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.feature_common.view_model.EchoFlowViewModel
import com.brbx.feature_common.view_model.injectDelegate
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiPlayerState
import com.brbx.player.model.toUi
import kotlinx.coroutines.flow.map

class PlayerViewModel : EchoFlowViewModel<UiPlayerState, PlayerIntent, Unit>(
    initialState = UiPlayerState(),
) {
    private val playbackController by injectDelegate<PlaybackController>()
    private val seekController by injectDelegate<SeekController>()
    private val playerStateObserver by injectDelegate<PlayerStateObserver>()

    init { playerStateObserver }

    val currentTrack = state.map { it.currentTrack?.toUi() }
    val currentTrackId = state.map { it.currentTrack?.id }
    val isPlaying = state.map { it.status == PlaybackStatus.Playing }

    override fun dispatchIntent(intent: PlayerIntent) = when (intent) {
        is PlayerIntent.TogglePlaying -> playbackController(intent)
        is PlayerIntent.Seek -> seekController(intent)
    }
}
