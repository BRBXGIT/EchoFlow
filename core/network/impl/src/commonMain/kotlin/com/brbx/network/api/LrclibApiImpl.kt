package com.brbx.network.api

import com.brbx.network.client.LrclibApiClientProvider
import com.brbx.network.model.LrcTrackLyrics
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class LrclibApiImpl(
    private val provider: LrclibApiClientProvider,
) : LrclibApi {
    override suspend fun getLyricsForTrack(
        trackName: String,
        artistName: String,
        duration: Long
    ): LrcTrackLyrics =
        provider.client.get(lyricsEndPoint(trackName, artistName, duration)).body()

    private companion object {
        fun lyricsEndPoint(
            trackName: String,
            artistName: String,
            duration: Long,
        ): String = "api/get?track_name=$trackName&artist_name=$artistName&duration=$duration"
    }
}