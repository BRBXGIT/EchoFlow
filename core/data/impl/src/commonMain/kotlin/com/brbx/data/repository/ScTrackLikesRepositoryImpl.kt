package com.brbx.data.repository

import com.brbx.data.common.toDomain
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.data.pagination.flowPaginator
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.Track
import com.brbx.domain.pagination.Paginator
import com.brbx.network.api.ScTrackLikesApi

internal class ScTrackLikesRepositoryImpl(
    private val scTrackLikesApi: ScTrackLikesApi,
    private val handler: NetworkResponseHandler,
) : ScTrackLikesRepository {
    override fun getTracks(): Paginator<Track> =
        flowPaginator(
            mapper = { it.toDomain() },
            keySelector = { it.urn }
        ) { next ->
            handler.handle { scTrackLikesApi.getTracks(url = next) }
        }

    override suspend fun like(urn: String): RequestResult<Unit> =
        handler.handle { scTrackLikesApi.like(urn) }

    override suspend fun unlike(urn: String): RequestResult<Unit> =
        handler.handle { scTrackLikesApi.unlike(urn) }
}