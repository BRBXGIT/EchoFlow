package com.brbx.data.datasource

import kotlinx.coroutines.flow.StateFlow

interface TrackLikesUrnsSource {
    val urns: StateFlow<Set<String>>
    val isLoaded: Boolean

    fun setAll(urns: Set<String>)
    fun add(urn: String)

    fun remove(urn: String)
}