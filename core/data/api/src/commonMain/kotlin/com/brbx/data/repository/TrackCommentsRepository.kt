package com.brbx.data.repository

import com.brbx.domain.model.Comment
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.pagination.Paginator

interface TrackCommentsRepository {
    suspend fun getCommentsList(trackUrn: String): RequestResult<List<Comment>>

    suspend fun getPaginatedComments(trackUrn: String): Paginator<Comment>
}