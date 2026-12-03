package com.brbx.network.api

import com.brbx.network.model.base.PaginatedDto
import com.brbx.network.model.common.TrackDto
import com.brbx.network.model.FeedItemDto

interface ScUserFeedApi {
    suspend fun getFeedTracks(url: String?): PaginatedDto<FeedItemDto<TrackDto>>
}
