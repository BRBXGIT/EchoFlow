package com.brbx.domain.use_case

import com.brbx.data.datasource.TrackLikesIdsSource
import com.brbx.domain.loader.TrackLikesIdsLoader
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import kotlinx.coroutines.flow.StateFlow

internal class GetTrackLikesIdsUseCaseImpl(
    private val loader: TrackLikesIdsLoader,
    private val trackLikesIdsSource: TrackLikesIdsSource,
) : GetTrackLikesIdsUseCase {

    override fun invoke(): RequestResult<StateFlow<Set<Long>>> {
        if (trackLikesIdsSource.isLoaded) return successIds

        return loader.loadAllLikedTracksIds().fold(
            onSuccess = { ids ->
                trackLikesIdsSource.setAll(ids)
                successIds
            },
            onException = { failure(it) }
        )
    }

    private val successIds get() = success(trackLikesIdsSource.ids)
}