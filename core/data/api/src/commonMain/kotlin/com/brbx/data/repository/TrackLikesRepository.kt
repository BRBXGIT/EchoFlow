package com.brbx.data.repository

import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.Track
import com.brbx.domain.pagination.Paginator

interface TrackLikesRepository {

    fun getTracks(url: String?): Paginator<Track>

    suspend fun like(urn: String): RequestResult<Unit>

    suspend fun unlike(urn: String): RequestResult<Unit>
}