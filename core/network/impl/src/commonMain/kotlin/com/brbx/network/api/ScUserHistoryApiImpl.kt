package com.brbx.network.api

import com.brbx.network.client.ScApiClientProvider
import com.brbx.network.model.base.ScCollectionDto
import com.brbx.network.model.common.ScTrackDto
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class ScUserHistoryApiImpl(
    private val clientProvider: ScApiClientProvider,
) : ScUserHistoryApi {
    override suspend fun getRecentlyPlayedTracks(): ScCollectionDto<ScTrackDto> =
        clientProvider.client.get(urlString = RecentlyPlayedEndPoint).body()

    private companion object {
        const val RecentlyPlayedEndPoint = "/me/recently-played/tracks"
    }
}