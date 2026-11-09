package com.brbx.network.api

import com.brbx.network.model.base.PaginatedDto
import com.brbx.network.model.common.TrackDto

interface LikesTracksApi {

    suspend fun getTracks(url: String?): PaginatedDto<TrackDto>

    suspend fun likeTrack(urn: String)

    suspend fun unlikeTrack(urn: String)
}