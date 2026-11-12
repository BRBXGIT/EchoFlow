package com.brbx.data.datasource

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class TrackLikesIdsSourceImpl : TrackLikesIdsSource {

    private val _ids = MutableStateFlow<Set<Long>>(emptySet())

    override val ids = _ids.asStateFlow()
    @Volatile
    override var isLoaded: Boolean = false
        private set

    override fun setAll(ids: Set<Long>) {
        _ids.value = ids
        isLoaded = true
    }

    override fun add(id: Long) = withLoaded { _ids.update { it + id } }

    override fun remove(id: Long) = withLoaded { _ids.update { it - id } }

    private fun withLoaded(action: () -> Unit) {
        if (isLoaded) action()
    }
}