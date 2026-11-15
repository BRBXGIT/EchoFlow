package com.brbx.network.api

import com.brbx.network.model.CommentDto
import com.brbx.network.model.base.PaginatedDto

interface TrackCommentsApi {
    suspend fun getCommentsList(trackUrn: String): List<CommentDto>

    suspend fun getPaginatedComments(trackUrn: String): PaginatedDto<CommentDto>
}