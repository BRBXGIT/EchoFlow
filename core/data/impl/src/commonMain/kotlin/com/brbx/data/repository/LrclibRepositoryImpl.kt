package com.brbx.data.repository

import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.domain.model.LyricLine
import com.brbx.domain.model.TrackLyrics
import com.brbx.domain.model.common.RequestResult
import com.brbx.network.api.LrclibApi
import com.brbx.network.model.LrcTrackDto

private val LrcRegex = Regex("""\[(\d{2,}):(\d{2})\.(\d{2,3})](.*)""")

internal class LrclibRepositoryImpl(
    private val api: LrclibApi,
    private val handler: NetworkResponseHandler,
) : LrclibRepository {
    override suspend fun getTrackLyrics(
        trackName: String,
        artistName: String,
        duration: Long
    ): RequestResult<TrackLyrics> =
        handler.handle { api.getTrackLyrics(trackName, artistName, duration).toDomain() }

    private fun LrcTrackDto.toDomain(): TrackLyrics {
        if (instrumental) return TrackLyrics.Instrumental
        if (syncedLyrics.isNotBlank()) {
            val parsedLines = parseSyncedLyrics(syncedLyrics)
            if (parsedLines.isNotEmpty()) {
                return TrackLyrics.Synced(parsedLines)
            }
        }
        if (plainLyrics.isNotBlank()) return TrackLyrics.Plain(plainLyrics)
        return TrackLyrics.Plain("")
    }

    private fun parseSyncedLyrics(syncedLyrics: String): List<LyricLine> {
        val tempLines = syncedLyrics.lines().mapNotNull { line ->
            val match = LrcRegex.find(line.trim()) ?: return@mapNotNull null
            val (minutes, seconds, fraction, text) = match.destructured

            val minMs = minutes.toLong() * 60_000L
            val secMs = seconds.toLong() * 1000L
            val fractionMs = if (fraction.length == 2) fraction.toLong() * 10L else fraction.toLong()

            val startTimeMs = minMs + secMs + fractionMs

            startTimeMs to text.trim()
        }.sortedBy { it.first }

        return tempLines.mapIndexed { index, (startMs, text) ->
            val endMs = if (index < tempLines.lastIndex) {
                tempLines[index + 1].first
            } else {
                startMs + 10_000L
            }

            LyricLine(
                startTimeMs = startMs,
                endTimeMs = endMs,
                text = text.takeIf { it.isNotEmpty() }
            )
        }
    }
}