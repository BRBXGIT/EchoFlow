package com.brbx.domain.loader

import com.brbx.data.repository.TrackLikesRepository
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.success

internal interface TrackLikesIdsLoader {
    fun loadAllLikedTracksIds(): RequestResult<Set<Long>>
}

internal class TrackLikesIdsLoaderImpl(
    private val repository: TrackLikesRepository,
) : TrackLikesIdsLoader {
    override fun loadAllLikedTracksIds(): RequestResult<Set<Long>> {
        val ids = mutableSetOf<Long>()
        var endReached = false
        while (!endReached) {
            val next = repository.getTracks().state.value
            next.exception?.let {
                return failure(it)
            } ?: ids.addAll(next.items.toIdsSet())
            endReached = next.endReached
        }
        return success(ids)
    }

    private fun List<Track>.toIdsSet() =
        this.map { it.id }.toSet()
}