package com.brbx.domain.use_case

import com.brbx.data.fetcher.ScTrackLikesUrnsFetcher
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.success
import com.brbx.domain.use_case.base.BaseTrackLikesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class IsTrackLikedUseCaseImpl(
    fetcher: ScTrackLikesUrnsFetcher
) : BaseTrackLikesUseCase(fetcher), IsTrackLikedUseCase {
    override fun invoke(urn: String): Flow<RequestResult<Boolean>> =
        withFetcherFlow { likesFlow ->
            likesFlow.map { urns -> success(urn in urns) }
        }
}