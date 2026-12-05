package com.brbx.domain.use_case

import com.brbx.data.repository.LrclibRepository
import com.brbx.domain.model.TrackLyrics
import com.brbx.domain.model.common.RequestResult

internal class GetTrackTextUseCaseImpl(
    private val repository: LrclibRepository,
) : GetTrackTextUseCase {
    override suspend fun invoke(
        trackName: String,
        artistName: String,
        duration: Long
    ): RequestResult<TrackLyrics> =
        repository.getTrackLyrics(trackName, artistName, duration)
}