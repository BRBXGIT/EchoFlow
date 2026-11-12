package com.brbx.domain.use_case.base

import com.brbx.data.fetcher.TrackLikesUrnsFetcher
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.foldSuspend
import com.brbx.domain.model.enums.RequestException

internal abstract class BaseTrackLikesUseCase(
    private val fetcher: TrackLikesUrnsFetcher,
) {
    protected fun <T> withFetcher(
        onException: (RequestException) -> RequestResult<T> = { failure(it) },
        onSuccess: (Set<String>) -> RequestResult<T>,
    ) =
        fetcher.fetch().fold(
            onSuccess = { onSuccess(it.value) },
            onException = onException,
        )

    protected suspend fun <T> withFetcherSuspend(
        onException: suspend (RequestException) -> RequestResult<T> = { failure(it) },
        onSuccess: suspend (Set<String>) -> RequestResult<T>,
    ) =
        fetcher.fetch().foldSuspend(
            onSuccess = { onSuccess(it.value) },
            onException = onException
        )
}