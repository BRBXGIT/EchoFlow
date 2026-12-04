package com.brbx.data.repository

import com.brbx.data.common.toDomain
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.data.pagination.flowPaginator
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.map
import com.brbx.domain.pagination.Paginator
import com.brbx.network.api.ScUserFeedApi
import com.brbx.network.model.base.ScPaginatedDto

internal class ScUserFeedRepositoryImpl(
    private val feedApi: ScUserFeedApi,
    private val handler: NetworkResponseHandler,
) : ScUserFeedRepository {
    override fun getFeedPaginator(): Paginator<Track> =
        flowPaginator(
            mapper = { it.toDomain() },
            keySelector = { it.urn },
        ) { next ->
            handler.handle { feedApi.getFeedTracks(url = next) }
                .map { pagedFeed ->
                    ScPaginatedDto(
                        collection = pagedFeed.collection.mapNotNull { it.origin },
                        nextHref = pagedFeed.nextHref,
                    )
                }
        }
}
