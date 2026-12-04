package com.brbx.data.datasource

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class ScTrackLikesUrnsSourceImpl : ScTrackLikesUrnsSource {

    private val _ids = MutableStateFlow<Set<String>>(emptySet())

    override val urns = _ids.asStateFlow()
    @Volatile
    override var isLoaded: Boolean = false
        private set

    override fun setAll(urns: Set<String>) {
        _ids.value = urns
        isLoaded = true
    }

    override fun add(urn: String) = withLoaded { _ids.update { it + urn } }

    override fun remove(urn: String) = withLoaded { _ids.update { it - urn } }

    private fun withLoaded(action: () -> Unit) {
        if (isLoaded) action()
    }
}