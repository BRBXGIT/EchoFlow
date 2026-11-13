package com.brbx.domain.use_case

import com.brbx.data.fetcher.TrackLikesUrnsFetcher
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.map
import com.brbx.domain.model.common.success
import com.brbx.domain.use_case.base.BaseTrackLikesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

internal class IsTrackLikedUseCaseImpl(
    fetcher: TrackLikesUrnsFetcher
) : BaseTrackLikesUseCase(fetcher), IsTrackLikedUseCase {
    override fun invoke(urn: String): Flow<RequestResult<Boolean>> =
        withFetcherFlow { likesFlow ->
            likesFlow.map { urns -> success(urn in urns) }
        }
}