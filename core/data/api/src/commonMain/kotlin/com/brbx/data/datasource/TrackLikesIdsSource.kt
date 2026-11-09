package com.brbx.data.datasource

import kotlinx.coroutines.flow.StateFlow

interface TrackLikesIdsSource {

    val ids: StateFlow<Set<Long>?>

    fun add(id: Long)

    fun remove(id: Long)
}