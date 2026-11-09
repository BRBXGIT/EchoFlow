package com.brbx.domain.model

import com.brbx.domain.model.common.Track
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.RequestException

data class PlayerState(
    val currentTrack: Track? = null,
    val currentPositionMs: Long = 0L,
    val queue: List<Track> = emptyList(),
    val status: PlaybackStatus = PlaybackStatus.Idle,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val exception: RequestException? = null,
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
