package com.brbx.data.repository

import com.brbx.domain.model.comment.Comment
import com.brbx.domain.model.comment.PostCommentAction
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.pagination.Paginator

interface ScTrackCommentsRepository {
    fun getComments(trackUrn: String): Paginator<Comment>

    suspend fun postComment(
        trackUrn: String,
        action: PostCommentAction,
    ): RequestResult<Comment>
}