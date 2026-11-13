package com.brbx.domain.model

import com.brbx.domain.model.common.Track
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.RequestException

data class PlayerState(
    val currentTrack: PlaybackTrack? = null,
    val queue: List<Track> = emptyList(),
    val progress: PlayerProgress = PlayerProgress(),
    val controls: PlayerControls = PlayerControls(),
    val exception: RequestException? = null,
) {
    fun updateTrack(block: PlaybackTrack.() -> PlaybackTrack): PlayerState =
        copy(currentTrack = currentTrack?.block())

    fun updateProgress(block: PlayerProgress.() -> PlayerProgress): PlayerState =
        copy(progress = progress.block())

    fun updateControls(block: PlayerControls.() -> PlayerControls): PlayerState =
        copy(controls = controls.block())
}

data class PlaybackTrack(
    val track: Track,
    val status: PlaybackStatus = PlaybackStatus.Idle,
)

data class PlayerProgress(
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
)

data class PlayerControls(
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
)

enum class RepeatMode {
    Off, One, All;

    fun next(): RepeatMode = when (this) {
        Off -> One
        One -> All
        All -> Off
    }

    fun isEnabled(): Boolean = this != Off
}