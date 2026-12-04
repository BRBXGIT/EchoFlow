package com.brbx.network.api

import com.brbx.network.client.ScApiClientProvider
import com.brbx.network.model.comment.ScCommentResponseDto
import com.brbx.network.model.base.ScPaginatedDto
import com.brbx.network.model.comment.ScCommentRequestDto
import com.brbx.network.utils.setupPaging
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class ScTrackCommentsApiImpl(
    private val provider: ScApiClientProvider,
) : ScTrackCommentsApi {
    override suspend fun postComment(
        trackUrn: String,
        request: ScCommentRequestDto,
    ): ScCommentResponseDto =
        provider.client.post(urlString = commentsEndPoint(trackUrn)) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    override suspend fun getComments(
        trackUrn: String,
        url: String?,
    ): ScPaginatedDto<ScCommentResponseDto> =
        provider.client.get(url ?: commentsEndPoint(trackUrn)) { setupPaging() }.body()

    private companion object {
        fun commentsEndPoint(urn: String) =
            "/tracks/$urn/comments"
    }
}