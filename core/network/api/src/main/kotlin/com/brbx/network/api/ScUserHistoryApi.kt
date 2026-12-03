package com.brbx.network.api

import com.brbx.network.model.base.ScCollectionDto
import com.brbx.network.model.common.ScTrackDto

interface ScUserHistoryApi {
    suspend fun getRecentlyPlayedTracks(): ScCollectionDto<ScTrackDto>
}
