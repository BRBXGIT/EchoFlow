package com.brbx.network.api

import com.brbx.network.model.base.PaginatedDto
import com.brbx.network.model.common.TrackDto

interface TrackLikesApi {

    suspend fun getTracks(url: String?): PaginatedDto<TrackDto>

    suspend fun like(urn: String)

    suspend fun unlike(urn: String)
}