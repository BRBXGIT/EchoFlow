package com.brbx.home.view_model

import com.brbx.domain.model.common.Track
import com.brbx.domain.pagination.Paginator
import java.util.concurrent.ConcurrentHashMap

internal class HomeTracksStore {

    private val tracksMap = ConcurrentHashMap<String, Track>()

    @Volatile
    var recent: List<Track> = emptyList()
        set(value) {
            field = value
            putTracks(value)
        }

    @Volatile
    var dailyMix: Paginator<Track>? = null
        set(value) {
            field = value
            putTracks(value?.state?.value?.items)
        }

    private fun putTracks(tracks: Iterable<Track>?) =
        tracks?.forEach { track -> tracksMap[track.urn] = track }
}
