package com.brbx.data.loader

import com.brbx.data.repository.ScTrackLikesRepository
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.success

internal interface TrackLikesUrnsLoader {
    suspend fun loadAllLikedTracksUrns(): RequestResult<Set<String>>
}

internal class TrackLikesUrnsLoaderImpl(
    private val repository: ScTrackLikesRepository,
) : TrackLikesUrnsLoader {
    override suspend fun loadAllLikedTracksUrns(): RequestResult<Set<String>> {
        val paginator = repository.getTracks()
        var lastCount = -1
        while (!paginator.state.value.endReached) {
            paginator.loadNext()
            val state = paginator.state.value
            state.error?.let {
                return failure(it)
            }
            if (state.items.size == lastCount) {
                break
            }
            lastCount = state.items.size
        }
        return success(paginator.state.value.items.toUrnsSet())
    }

    private fun List<Track>.toUrnsSet(): Set<String> =
        map { it.urn }.toSet()
}