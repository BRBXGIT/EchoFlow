package com.brbx.data.repository

import com.brbx.domain.model.Comment
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.pagination.Paginator

interface TrackCommentsRepository {
    suspend fun getLatestComments(trackUrn: String): RequestResult<List<Comment>>

    fun getFullComments(trackUrn: String): Paginator<Comment>
}