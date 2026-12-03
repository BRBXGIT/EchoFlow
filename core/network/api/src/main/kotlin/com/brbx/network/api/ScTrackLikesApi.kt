package com.brbx.network.api

import com.brbx.network.model.base.ScPaginatedDto
import com.brbx.network.model.common.ScTrackDto

interface ScTrackLikesApi {

    suspend fun getTracks(url: String?): ScPaginatedDto<ScTrackDto>

    suspend fun like(urn: String)

    suspend fun unlike(urn: String)
}