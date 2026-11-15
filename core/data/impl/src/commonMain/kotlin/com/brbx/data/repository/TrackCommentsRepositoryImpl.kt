package com.brbx.data.repository

import com.brbx.data.common.toDomain
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.data.pagination.flowPaginator
import com.brbx.domain.model.Comment
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.pagination.Paginator
import com.brbx.network.api.TrackCommentsApi
import com.brbx.network.model.CommentDto

internal class TrackCommentsRepositoryImpl(
    private val api: TrackCommentsApi,
    private val handler: NetworkResponseHandler,
) : TrackCommentsRepository {
    override suspend fun getCommentsList(trackUrn: String): RequestResult<List<Comment>> =
        handler.handle { api.getCommentsList(trackUrn).map { it.toDomain() } }

    override suspend fun getPaginatedComments(trackUrn: String): Paginator<Comment> =
        flowPaginator(
            mapper = { it.toDomain() },
            keySelector = { it },
        ) {
            handler.handle { api.getPaginatedComments(trackUrn) }
        }

    private fun CommentDto.toDomain() =
        Comment(
            body = body,
            timestamp = timestamp,
            user = user.toDomain(),
        )
}