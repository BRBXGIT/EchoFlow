package com.brbx.network.api

import com.brbx.network.client.ApiClientProvider
import com.brbx.network.model.base.ScPaginatedDto
import com.brbx.network.model.common.ScTrackDto
import com.brbx.network.model.ScFeedItemDto
import com.brbx.network.utils.setupPaging
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class ScUserFeedApiImpl(
    private val clientProvider: ApiClientProvider,
) : ScUserFeedApi {
    override suspend fun getFeedTracks(url: String?): ScPaginatedDto<ScFeedItemDto<ScTrackDto>> =
        clientProvider.client.get(urlString = url ?: FeedTracksEndPoint) { setupPaging() }.body()

    private companion object {
        const val FeedTracksEndPoint = "/me/feed/tracks"
    }
}
