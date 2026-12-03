package com.brbx.data.loader

import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import com.brbx.domain.model.enums.RequestError
import com.brbx.network.api.ScTrackApi

internal interface TrackStreamsLoader {
    suspend fun load(urn: String): RequestResult<String>
}

internal class TrackStreamsLoaderImpl(
    private val scTrackApi: ScTrackApi,
    private val handler: NetworkResponseHandler,
) : TrackStreamsLoader {

    override suspend fun load(urn: String): RequestResult<String> =
        handler.handle {
            val streams = scTrackApi.getTrackStreams(urn)
            streams.hlsAac160
                ?: streams.hlsMp3128
                ?: streams.hlsPreviewMp3128
        }.fold(
            onError = ::failure,
            onSuccess = { url ->
                if (!url.isNullOrBlank()) success(url) else failure(RequestError.Unknown)
            },
        )
}