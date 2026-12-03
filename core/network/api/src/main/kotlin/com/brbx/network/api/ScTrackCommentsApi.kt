package com.brbx.network.api

import com.brbx.network.model.comment.CommentResponseDto
import com.brbx.network.model.base.PaginatedDto
import com.brbx.network.model.comment.CommentRequestDto

interface ScTrackCommentsApi {
    suspend fun postComment(
        trackUrn: String,
        request: CommentRequestDto,
    ): CommentResponseDto

    suspend fun getComments(
        trackUrn: String,
        url: String?,
    ): PaginatedDto<CommentResponseDto>
}