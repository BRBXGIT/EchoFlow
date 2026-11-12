package com.brbx.domain.use_case

import com.brbx.data.fetcher.TrackLikesUrnsFetcher
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import com.brbx.domain.use_case.base.BaseTrackLikesUseCase

internal class IsTrackLikedUseCaseImpl(
    fetcher: TrackLikesUrnsFetcher
) : BaseTrackLikesUseCase(fetcher), IsTrackLikedUseCase {
    override fun invoke(urn: String): RequestResult<Boolean> =
        withFetcher { success(urn in it) }
}