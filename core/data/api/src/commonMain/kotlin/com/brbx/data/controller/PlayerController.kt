package com.brbx.data.controller

import com.brbx.domain.model.PlayerState
import com.brbx.domain.model.common.Track
import kotlinx.coroutines.flow.StateFlow

interface PlayerController {
    val playerState: StateFlow<PlayerState>

    fun pause()
    fun resume()

    fun setQueue(tracks: List<Track>, startIndex: Int)
    fun addToQueue(track: Track?)
    fun moveQueueItem(fromIndex: Int, toIndex: Int)

    fun seekTo(positionMs: Long)
    fun skipToNext()
    fun skipToPrevious()

    fun toggleRepeatMode()
    fun toggleShuffleMode()
}