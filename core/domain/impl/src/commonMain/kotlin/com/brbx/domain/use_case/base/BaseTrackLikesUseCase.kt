package com.brbx.domain.use_case.base

import com.brbx.data.fetcher.ScTrackLikesUrnsFetcher
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.foldSuspend
import com.brbx.domain.model.enums.RequestError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

internal abstract class BaseTrackLikesUseCase(
    private val fetcher: ScTrackLikesUrnsFetcher,
) {
    protected suspend fun <T> withFetcher(
        onError: suspend (RequestError) -> RequestResult<T> = { failure(it) },
        onSuccess: suspend (Set<String>) -> RequestResult<T>,
    ) =
        fetcher.fetch().foldSuspend(
            onSuccess = { onSuccess(it.value) },
            onError = onError,
        )

    protected fun <T> withFetcherFlow(
        onError: (RequestError) -> Flow<RequestResult<T>> = { flowOf(failure(it)) },
        onSuccess: (StateFlow<Set<String>>) -> Flow<RequestResult<T>>,
    ): Flow<RequestResult<T>> = flow {
        fetcher.fetch().fold(
            onSuccess = { emitAll(onSuccess(it)) },
            onError = { emitAll(onError(it)) },
        )
    }
}