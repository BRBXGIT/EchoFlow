package com.brbx.data.controller

import com.brbx.domain.model.PlayerState
import com.brbx.domain.model.common.Track
import kotlinx.coroutines.flow.Flow

interface PlayerController {
    val playerState: Flow<PlayerState>

    fun pause()
    fun resume()

    fun setQueue(tracks: List<Track>, startIndex: Int)
    fun addToQueue(track: Track?)

    fun seekTo(positionMs: Long)
    fun skipToNext()
    fun skipToPrevious()

    fun toggleRepeatMode()
}