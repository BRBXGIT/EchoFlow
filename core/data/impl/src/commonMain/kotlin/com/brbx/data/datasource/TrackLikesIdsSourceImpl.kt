package com.brbx.data.datasource

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class TrackLikesIdsSourceImpl : TrackLikesIdsSource {

    private val _ids = MutableStateFlow<Set<Long>?>(null)
    private val asSet = _ids.value?.toMutableSet()

    override val ids = _ids.asStateFlow()

    override fun add(id: Long) {
        _ids.value = asSet?.apply { add(id) } ?: setOf(id)
    }

    override fun remove(id: Long) {
        _ids.value = asSet?.apply { remove(id) } ?: setOf(id)
    }
}