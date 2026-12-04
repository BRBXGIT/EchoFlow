package com.brbx.data.repository

import com.brbx.data.common.toDomain
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.domain.model.base.ItemsCollection
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import com.brbx.network.api.ScUserHistoryApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class ScUserHistoryRepositoryImpl(
    private val scUserHistoryApi: ScUserHistoryApi,
    private val handler: NetworkResponseHandler,
) : ScUserHistoryRepository {

    private val _recentTracks = MutableStateFlow<ItemsCollection<Track>?>(value = ItemsCollection())
    override val recentTracks = _recentTracks.asStateFlow()

    override suspend fun loadRecentTracks(): RequestResult<ItemsCollection<Track>> =
        handler.handle { scUserHistoryApi.getRecentlyPlayedTracks() }
            .fold(
                onError = { e -> failure(error = e) },
                onSuccess = { dto ->
                    val mapped = dto.toDomain { trackDto -> trackDto.toDomain() }
                    _recentTracks.value = mapped
                    success(value = mapped)
                },
            )
}
