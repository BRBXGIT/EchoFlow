package com.brbx.data.fetcher

import com.brbx.domain.model.common.RequestResult
import kotlinx.coroutines.flow.StateFlow

interface ScTrackLikesUrnsFetcher {
    suspend fun fetch(): RequestResult<StateFlow<Set<String>>>
}