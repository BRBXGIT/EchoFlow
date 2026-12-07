package com.brbx.domain.use_case

import com.brbx.domain.model.TrackLyrics
import com.brbx.domain.model.common.RequestResult

fun interface GetTrackLyricsUseCase {
    suspend operator fun invoke(
        trackName: String,
        artistName: String,
        durationMs: Long,
    ): RequestResult<TrackLyrics>
}