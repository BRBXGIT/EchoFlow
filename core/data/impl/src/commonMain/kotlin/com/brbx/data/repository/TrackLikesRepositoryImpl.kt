package com.brbx.data.repository

import com.brbx.data.common.toDomain
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.data.pagination.flowPaginator
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.Track
import com.brbx.domain.pagination.Paginator
import com.brbx.network.api.TrackLikesApi

internal class TrackLikesRepositoryImpl(
    private val trackLikesApi: TrackLikesApi,
    private val handler: NetworkResponseHandler,
) : TrackLikesRepository {
    override fun getTracks(url: String?): Paginator<Track> =
        flowPaginator(
            mapper = { it.toDomain() },
            keySelector = { it.id }
        ) { next ->
            handler.handle { trackLikesApi.getTracks(url = next) }
        }

    override suspend fun like(urn: String): RequestResult<Unit> =
        handler.handle { trackLikesApi.like(urn) }

    override suspend fun unlike(urn: String): RequestResult<Unit> =
        handler.handle { trackLikesApi.unlike(urn) }
}