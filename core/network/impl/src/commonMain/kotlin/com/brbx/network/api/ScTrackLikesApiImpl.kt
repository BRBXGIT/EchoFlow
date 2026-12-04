package com.brbx.network.api

import com.brbx.network.client.ScApiClientProvider
import com.brbx.network.model.base.ScPaginatedDto
import com.brbx.network.model.common.ScTrackDto
import com.brbx.network.utils.setupPaging
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post

internal class ScTrackLikesApiImpl(
    private val clientProvider: ScApiClientProvider,
) : ScTrackLikesApi {

    override suspend fun getTracks(url: String?): ScPaginatedDto<ScTrackDto> =
        clientProvider.client.get(urlString = url ?: LikesEndPoint) { setupPaging() }.body()

    override suspend fun like(urn: String) {
        clientProvider.client.post(urlString = likesInteractionEndPoint(urn))
    }

    override suspend fun unlike(urn: String) {
        clientProvider.client.delete(urlString = likesInteractionEndPoint(urn))
    }

    private companion object {
        private const val Likes = "/likes/tracks"

        const val LikesEndPoint = "/me/likes/tracks"
        fun likesInteractionEndPoint(urn: String) = "$Likes/$urn"
    }
}