package com.brbx.domain.use_case.base

import com.brbx.data.fetcher.TrackLikesUrnsFetcher
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.foldSuspend
import com.brbx.domain.model.enums.RequestException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

internal abstract class BaseTrackLikesUseCase(
    private val fetcher: TrackLikesUrnsFetcher,
) {
    protected suspend fun <T> withFetcher(
        onException: suspend (RequestException) -> RequestResult<T> = { failure(it) },
        onSuccess: suspend (Set<String>) -> RequestResult<T>,
    ) =
        fetcher.fetch().foldSuspend(
            onSuccess = { onSuccess(it.value) },
            onException = onException,
        )

    protected fun <T> withFetcherFlow(
        onException: (RequestException) -> Flow<RequestResult<T>> = { flowOf(failure(it)) },
        onSuccess: (StateFlow<Set<String>>) -> Flow<RequestResult<T>>,
    ): Flow<RequestResult<T>> = flow {
        fetcher.fetch().fold(
            onSuccess = { emitAll(onSuccess(it)) },
            onException = { emitAll(onException(it)) },
        )
    }
}