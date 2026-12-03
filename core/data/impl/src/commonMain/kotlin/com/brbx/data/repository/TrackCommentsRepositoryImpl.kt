package com.brbx.data.repository

import com.brbx.data.common.toDomain
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.data.pagination.flowPaginator
import com.brbx.domain.model.comment.Comment
import com.brbx.domain.model.comment.PostCommentAction
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.pagination.Paginator
import com.brbx.network.api.ScTrackCommentsApi
import com.brbx.network.model.base.PaginatedDto
import com.brbx.network.model.comment.CommentRequestDto
import com.brbx.network.model.comment.CommentResponseDto
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class TrackCommentsRepositoryImpl(
    private val api: ScTrackCommentsApi,
    private val handler: NetworkResponseHandler,
) : TrackCommentsRepository {

    private val mutex = Mutex()
    private val postedCommentsByTrack = mutableMapOf<String, List<CommentResponseDto>>()

    override fun getComments(trackUrn: String): Paginator<Comment> =
        flowPaginator(
            mapper = { it.toDomain() },
            keySelector = { it.urn },
        ) { next ->
            handler.handle {
                val page = api.getComments(trackUrn, url = next)
                if (next == null) mergePendingComments(trackUrn, page) else page
            }
        }

    override suspend fun postComment(
        trackUrn: String,
        action: PostCommentAction,
    ): RequestResult<Comment> =
        handler.handle {
            api.postComment(trackUrn, action.toDto())
                .also { addPendingComment(trackUrn, it) }
                .toDomain()
        }

    private suspend fun addPendingComment(trackUrn: String, comment: CommentResponseDto) =
        mutex.withLock {
            val current = postedCommentsByTrack[trackUrn].orEmpty()
            postedCommentsByTrack[trackUrn] = listOf(comment) + current.filterNot { it.urn == comment.urn }
        }

    private suspend fun mergePendingComments(
        trackUrn: String,
        page: PaginatedDto<CommentResponseDto>,
    ): PaginatedDto<CommentResponseDto> =
        mutex.withLock {
            val pending = postedCommentsByTrack[trackUrn]
            if (pending.isNullOrEmpty()) return@withLock page

            val serverUrns = page.collection.mapTo(mutableSetOf()) { it.urn }
            val stillPending = pending.filterNot { it.urn in serverUrns }

            if (stillPending.isEmpty()) {
                postedCommentsByTrack.remove(trackUrn)
                page
            } else {
                postedCommentsByTrack[trackUrn] = stillPending
                page.copy(collection = stillPending + page.collection)
            }
        }

    private fun CommentResponseDto.toDomain() = Comment(
        urn = urn,
        body = body,
        timestamp = timestamp,
        user = user.toDomain(),
    )

    private fun PostCommentAction.toDto() = CommentRequestDto(
        comment = CommentRequestDto.Comment(
            body = comment,
            timestamp = timestamp,
        )
    )
}