package com.brbx.data.datasource

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class TrackLikesIdsSourceImpl : TrackLikesIdsSource {

    private val _ids = MutableStateFlow<Set<Long>?>(null)
    override val ids = _ids.asStateFlow()

    override fun setAll(ids: Set<Long>) {
        _ids.value = ids
    }


    override fun add(id: Long) = _ids.update { it?.plus(id) }

    override fun remove(id: Long) = _ids.update { it?.minus(id) }
}