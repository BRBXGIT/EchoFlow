package com.brbx.data.fetcher

import com.brbx.data.datasource.ScTrackLikesUrnsSource
import com.brbx.data.loader.TrackLikesUrnsLoader
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class ScTrackLikesUrnsFetcherImpl(
    private val loader: TrackLikesUrnsLoader,
    private val scTrackLikesUrnsSource: ScTrackLikesUrnsSource,
) : ScTrackLikesUrnsFetcher {

    private val mutex = Mutex()

    override suspend fun fetch(): RequestResult<StateFlow<Set<String>>> = mutex.withLock {
        if (scTrackLikesUrnsSource.isLoaded) return successUrns

        return loader.loadAllLikedTracksUrns().fold(
            onSuccess = { urns ->
                scTrackLikesUrnsSource.setAll(urns)
                successUrns
            },
            onError = { failure(it) },
        )
    }

    private val successUrns get() = success(scTrackLikesUrnsSource.urns)
}