package com.brbx.data.repository

import com.brbx.domain.model.TrackLyrics
import com.brbx.domain.model.common.RequestResult

interface LrclibRepository {
    suspend fun getTrackLyrics(
        trackName: String,
        artistName: String,
        durationMs: Long,
    ): RequestResult<TrackLyrics>
}