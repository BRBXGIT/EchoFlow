package com.brbx.domain.use_case

import com.brbx.data.datasource.ScTrackLikesUrnsSource
import com.brbx.data.fetcher.ScTrackLikesUrnsFetcher
import com.brbx.data.repository.ScTrackLikesRepository
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import com.brbx.domain.use_case.base.BaseTrackLikesUseCase

internal class ToggleTrackLikeUseCaseImpl(
    private val repository: ScTrackLikesRepository,
    private val source: ScTrackLikesUrnsSource,
    fetcher: ScTrackLikesUrnsFetcher,
) : BaseTrackLikesUseCase(fetcher), ToggleTrackLikeUseCase {

    override suspend fun invoke(urn: String): RequestResult<Unit> =
        withFetcher { toggleLike(urn, isLiked = urn in it) }

    private suspend fun toggleLike(urn: String, isLiked: Boolean): RequestResult<Unit> =
        when (isLiked) {
            true -> repository.unlike(urn)
            false -> repository.like(urn)
        }.fold(
            onSuccess = {
                if (isLiked) source.remove(urn) else source.add(urn)
                success(Unit)
            },
            onError = { failure(it) }
        )
}