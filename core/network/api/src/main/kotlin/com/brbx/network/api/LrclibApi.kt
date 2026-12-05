package com.brbx.network.api

import com.brbx.network.model.LrcTrackDto

interface LrclibApi {
    suspend fun getTrackLyrics(
        trackName: String,
        artistName: String,
        duration: Long,
    ): LrcTrackDto
}