package com.brbx.network.api

import com.brbx.network.client.ScApiClientProvider
import com.brbx.network.model.ScTracksStreamsDto
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class ScTrackApiImpl(
    private val clientProvider: ScApiClientProvider,
) : ScTrackApi {
    override suspend fun getTrackStreams(urn: String): ScTracksStreamsDto =
        clientProvider.client.get(urlString = trackStreamsEndPoint(urn)).body()

    private companion object {
        fun trackStreamsEndPoint(urn: String) = "/tracks/$urn/streams"
    }
}