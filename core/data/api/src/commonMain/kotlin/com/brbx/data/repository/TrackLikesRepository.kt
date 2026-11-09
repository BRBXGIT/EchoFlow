package com.brbx.data.repository

import com.brbx.domain.model.common.Track
import com.brbx.domain.pagination.Paginator

interface TrackLikesRepository {
    suspend fun getTracks(url: String?): Paginator<Track>
}