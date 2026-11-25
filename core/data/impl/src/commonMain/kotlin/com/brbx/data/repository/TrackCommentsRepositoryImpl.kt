package com.brbx.data.repository

import com.brbx.data.common.toDomain
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.data.pagination.flowPaginator
import com.brbx.domain.model.comment.Comment
import com.brbx.domain.model.comment.PostCommentAction
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.pagination.Paginator
import com.brbx.network.api.TrackCommentsApi
import com.brbx.network.model.comment.CommentRequestDto
import com.brbx.network.model.comment.CommentResponseDto

internal class TrackCommentsRepositoryImpl(
    private val api: TrackCommentsApi,
    private val handler: NetworkResponseHandler,
) : TrackCommentsRepository {
    override fun getComments(trackUrn: String): Paginator<Comment> =
        flowPaginator(
            mapper = { it.toDomain() },
            keySelector = { it },
        ) { next ->
            handler.handle { api.getComments(trackUrn, url = next) }
        }

    override suspend fun postComment(
        trackUrn: String,
        action: PostCommentAction,
    ): RequestResult<Unit> =
        handler.handle { api.postComment(trackUrn, action.toDto()) }

    private fun CommentResponseDto.toDomain() =
        Comment(
            urn = urn,
            body = body,
            timestamp = timestamp,
            user = user.toDomain(),
        )

    private fun PostCommentAction.toDto() =
        CommentRequestDto(
            comment = CommentRequestDto.Comment(
                body = comment,
                timestamp = timestamp,
            )
        )
}