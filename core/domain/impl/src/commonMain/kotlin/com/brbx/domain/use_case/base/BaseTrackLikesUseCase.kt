package com.brbx.domain.use_case.base

import com.brbx.data.fetcher.TrackLikesUrnsFetcher
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.foldSuspend

internal abstract class BaseTrackLikesUseCase(
    private val fetcher: TrackLikesUrnsFetcher,
) {
    protected fun <T> withFetcher(
        onSuccess: (Set<String>) -> RequestResult<T>,
    ) =
        fetcher.fetch().fold(
            onSuccess = { onSuccess(it.value) },
            onException = { failure(it) }
        )

    protected suspend fun <T> withFetcherSuspend(
        onSuccess: suspend (Set<String>) -> RequestResult<T>,
    ) =
        fetcher.fetch().foldSuspend(
            onSuccess = { onSuccess(it.value) },
            onException = { failure(it) }
        )
}