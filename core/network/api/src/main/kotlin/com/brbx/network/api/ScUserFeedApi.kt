package com.brbx.network.api

import com.brbx.network.model.base.ScPaginatedDto
import com.brbx.network.model.common.ScTrackDto
import com.brbx.network.model.ScFeedItemDto

interface ScUserFeedApi {
    suspend fun getFeedTracks(url: String?): ScPaginatedDto<ScFeedItemDto<ScTrackDto>>
}
