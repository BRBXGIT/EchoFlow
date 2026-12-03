package com.brbx.network.api

import com.brbx.network.model.ScTracksStreamsDto

interface ScTrackApi {
    suspend fun getTrackStreams(urn: String): ScTracksStreamsDto
}