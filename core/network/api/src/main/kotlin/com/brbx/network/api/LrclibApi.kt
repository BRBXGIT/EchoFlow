package com.brbx.network.api

import com.brbx.network.model.LrcTrackLyrics

interface LrclibApi {
    suspend fun getLyricsForTrack(
        trackName: String,
        artistName: String,
        duration: Long,
    ): LrcTrackLyrics
}