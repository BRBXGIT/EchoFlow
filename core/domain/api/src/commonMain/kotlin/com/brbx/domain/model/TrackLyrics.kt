package com.brbx.domain.model

sealed interface TrackLyrics {
    data object Instrumental : TrackLyrics

    data object NotFound : TrackLyrics

    @JvmInline value class Plain(val text: String) : TrackLyrics

    @JvmInline value class Synced(val lines: List<LyricLine>) : TrackLyrics
}

data class LyricLine(
    val startTimeMs: Long,
    val endTimeMs: Long,
    val text: String?,
)