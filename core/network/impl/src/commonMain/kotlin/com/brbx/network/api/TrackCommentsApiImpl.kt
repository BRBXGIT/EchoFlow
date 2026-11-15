package com.brbx.network.api

import com.brbx.network.client.ApiClientProvider
import com.brbx.network.model.CommentDto
import com.brbx.network.model.base.PaginatedDto
import com.brbx.network.utils.setupPaging
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post

internal class TrackCommentsApiImpl(
    private val provider: ApiClientProvider,
) : TrackCommentsApi {
    override suspend fun getCommentsList(trackUrn: String): List<CommentDto> =
        provider.client.post(commentsEndPoint(trackUrn)).body()

    override suspend fun getPaginatedComments(trackUrn: String): PaginatedDto<CommentDto> =
        provider.client.get(commentsEndPoint(trackUrn)) { setupPaging() }.body()

    private companion object {
        fun commentsEndPoint(urn: String) =
            "/tracks/$urn/comments"
    }
}