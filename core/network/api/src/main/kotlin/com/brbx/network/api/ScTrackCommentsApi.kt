package com.brbx.network.api

import com.brbx.network.model.comment.ScCommentResponseDto
import com.brbx.network.model.base.ScPaginatedDto
import com.brbx.network.model.comment.ScCommentRequestDto

interface ScTrackCommentsApi {
    suspend fun postComment(
        trackUrn: String,
        request: ScCommentRequestDto,
    ): ScCommentResponseDto

    suspend fun getComments(
        trackUrn: String,
        url: String?,
    ): ScPaginatedDto<ScCommentResponseDto>
}