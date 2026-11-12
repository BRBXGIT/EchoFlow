package com.brbx.domain.loader

import com.brbx.data.repository.TrackLikesRepository
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.success

internal interface TrackLikesUrnsLoader {
    fun loadAllLikedTracksUrns(): RequestResult<Set<String>>
}

internal class TrackLikesUrnsLoaderImpl(
    private val repository: TrackLikesRepository,
) : TrackLikesUrnsLoader {
    override fun loadAllLikedTracksUrns(): RequestResult<Set<String>> {
        val ids = mutableSetOf<String>()
        var endReached = false
        while (!endReached) {
            val next = repository.getTracks().state.value
            next.exception?.let {
                return failure(it)
            } ?: ids.addAll(next.items.toUrnsSet())
            endReached = next.endReached
        }
        return success(ids)
    }

    private fun List<Track>.toUrnsSet() =
        this.map { it.urn }.toSet()
}