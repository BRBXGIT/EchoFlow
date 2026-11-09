package com.brbx.network.api

import com.brbx.network.client.AuthApiClientProvider
import com.brbx.network.model.base.PaginatedDto
import com.brbx.network.model.common.TrackDto
import com.brbx.network.utils.setupPaging
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post

internal class LikesTracksApiImpl(
    private val clientProvider: AuthApiClientProvider,
) : LikesTracksApi {

    override suspend fun getTracks(url: String?): PaginatedDto<TrackDto> =
        clientProvider.client.get(urlString = url ?: LikesEndPoint) { setupPaging() }.body()

    override suspend fun likeTrack(urn: String) {
        clientProvider.client.post(urlString = likesInteractionEndPoint(urn))
    }

    override suspend fun unlikeTrack(urn: String) {
        clientProvider.client.delete(urlString = likesInteractionEndPoint(urn))
    }

    private companion object {
        const val LikesEndPoint = "/me/likes/tracks"

        fun likesInteractionEndPoint(urn: String) = "$LikesEndPoint/$urn"
    }
}