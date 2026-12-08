package com.brbx.domain.use_case

import com.brbx.data.repository.LrclibRepository
import com.brbx.domain.model.TrackLyrics
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import com.brbx.domain.model.enums.RequestError

internal class GetTrackLyricsUseCaseImpl(
    private val repository: LrclibRepository,
) : GetTrackLyricsUseCase {
    override suspend fun invoke(
        trackName: String,
        artistName: String,
        durationMs: Long,
    ): RequestResult<TrackLyrics> =
        repository.getTrackLyrics(trackName, artistName, durationMs)
            .fold(
                onSuccess = ::success,
                onError = { e ->
                    if (e == RequestError.NotFound) {
                        success(TrackLyrics.NotFound)
                    } else failure(e)
                }
            )
}