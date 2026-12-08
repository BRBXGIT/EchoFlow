package com.brbx.network.api

import com.brbx.network.client.LrclibApiClientProvider
import com.brbx.network.model.LrcTrackDto
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class LrclibApiImpl(
    private val provider: LrclibApiClientProvider,
) : LrclibApi {
    override suspend fun getTrackLyrics(
        trackName: String,
        artistName: String,
        duration: Long
    ): LrcTrackDto =
        provider.client.get(LyricsEndPoint) {
            parameter("track_name", trackName)
            parameter("artist_name", artistName)
            parameter("duration", duration)
        }.body()

    private companion object {
        const val LyricsEndPoint = "api/get"
    }
}