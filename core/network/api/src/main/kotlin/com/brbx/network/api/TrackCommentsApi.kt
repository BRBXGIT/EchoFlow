package com.brbx.network.api

import com.brbx.network.model.CommentDto
import com.brbx.network.model.base.PaginatedDto

interface TrackCommentsApi {
    suspend fun postComment(trackUrn: String): List<CommentDto> // TODO, Fix post comments logic

    suspend fun getComments(trackUrn: String): PaginatedDto<CommentDto>
}