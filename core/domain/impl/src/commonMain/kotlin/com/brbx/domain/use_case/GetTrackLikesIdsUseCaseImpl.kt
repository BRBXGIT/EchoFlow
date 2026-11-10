package com.brbx.domain.use_case

import com.brbx.data.datasource.TrackLikesIdsSource
import com.brbx.domain.loader.TrackLikesIdsLoader
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull

internal class GetTrackLikesIdsUseCaseImpl(
    private val loader: TrackLikesIdsLoader,
    private val trackLikesIdsSource: TrackLikesIdsSource,
) : GetTrackLikesIdsUseCase {

    override fun invoke(): RequestResult<Flow<Set<Long>>> {
        if (trackLikesIdsSource.ids.value != null) {
            return success(trackLikesIdsSource.ids.filterNotNull())
        }

        return loader.loadAllLikedTracksIds().fold(
            onSuccess = { ids ->
                trackLikesIdsSource.setAll(ids)
                success(trackLikesIdsSource.ids.filterNotNull())
            },
            onException = { failure(it) }
        )
    }
}