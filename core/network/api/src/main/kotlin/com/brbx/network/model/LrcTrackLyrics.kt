package com.brbx.network.model

import kotlinx.serialization.Serializable

@Serializable
data class LrcTrackLyrics(
    val id: Int,
    val plainLyrics: String,
    val syncedLyrics: String,
    val instrumental: Boolean = false,
)