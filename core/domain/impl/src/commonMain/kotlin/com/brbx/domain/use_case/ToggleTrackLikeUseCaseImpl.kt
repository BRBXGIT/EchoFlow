package com.brbx.domain.use_case

import com.brbx.data.datasource.TrackLikesUrnsSource
import com.brbx.data.repository.TrackLikesRepository
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import kotlinx.coroutines.flow.first

internal class ToggleTrackLikeUseCaseImpl(
    private val repository: TrackLikesRepository,
    private val source: TrackLikesUrnsSource,
    private val fetchTrackLikesUrnsUseCase: FetchTrackLikesUrnsUseCase,
) : ToggleTrackLikeUseCase {

    override suspend fun invoke(urn: String): RequestResult<Unit> =
        fetchTrackLikesUrnsUseCase().fold(
            onSuccess = { flow -> toggleLike(urn, isLiked = urn in flow.first()) },
            onException = { failure(it) }
        )

    private suspend fun toggleLike(urn: String, isLiked: Boolean): RequestResult<Unit> =
        when (isLiked) {
            true -> repository.unlike(urn)
            false -> repository.like(urn)
        }.fold(
            onSuccess = {
                if (isLiked) source.remove(urn) else source.add(urn)
                success(Unit)
            },
            onException = { failure(it) }
        )
}