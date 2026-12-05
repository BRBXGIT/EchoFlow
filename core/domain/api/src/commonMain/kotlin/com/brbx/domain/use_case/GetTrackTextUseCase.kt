package com.brbx.domain.use_case

import com.brbx.domain.model.TrackLyrics
import com.brbx.domain.model.common.RequestResult

fun interface GetTrackTextUseCase {
    suspend operator fun invoke(
        trackName: String,
        artistName: String,
        duration: Long,
    ): RequestResult<TrackLyrics>
}