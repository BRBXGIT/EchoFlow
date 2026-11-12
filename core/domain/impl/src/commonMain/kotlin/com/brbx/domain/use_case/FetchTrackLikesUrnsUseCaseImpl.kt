package com.brbx.domain.use_case

import com.brbx.data.datasource.TrackLikesUrnsSource
import com.brbx.domain.loader.TrackLikesUrnsLoader
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import kotlinx.coroutines.flow.StateFlow

internal class FetchTrackLikesUrnsUseCaseImpl(
    private val loader: TrackLikesUrnsLoader,
    private val trackLikesUrnsSource: TrackLikesUrnsSource,
) : FetchTrackLikesUrnsUseCase {

    override fun invoke(): RequestResult<StateFlow<Set<String>>> {
        if (trackLikesUrnsSource.isLoaded) return successUrns

        return loader.loadAllLikedTracksUrns().fold(
            onSuccess = { urns ->
                trackLikesUrnsSource.setAll(urns)
                successUrns
            },
            onException = { failure(it) }
        )
    }

    private val successUrns get() = success(trackLikesUrnsSource.urns)
}