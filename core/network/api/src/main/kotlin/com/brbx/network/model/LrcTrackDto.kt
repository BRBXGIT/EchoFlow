package com.brbx.network.model

import kotlinx.serialization.Serializable

@Serializable
data class LrcTrackDto(
    val id: Int,
    val plainLyrics: String? = null,
    val syncedLyrics: String? = null,
    val instrumental: Boolean = false,
)