package com.brbx.data.datasource

import kotlinx.coroutines.flow.StateFlow

interface TrackLikesIdsSource {
    val ids: StateFlow<Set<Long>>
    val isLoaded: Boolean

    fun setAll(ids: Set<Long>)
    fun add(id: Long)

    fun remove(id: Long)
}