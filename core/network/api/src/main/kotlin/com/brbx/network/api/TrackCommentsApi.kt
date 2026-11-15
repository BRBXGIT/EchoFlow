package com.brbx.network.api

import com.brbx.network.model.CommentDto
import com.brbx.network.model.base.PaginatedDto

interface TrackCommentsApi {
    suspend fun getLatestComments(trackUrn: String): List<CommentDto>

    suspend fun getFullComments(trackUrn: String): PaginatedDto<CommentDto>
}