package com.brbx.network.api

import com.brbx.network.model.TracksStreamsDto

interface ScTrackApi {
    suspend fun getTrackStreams(urn: String): TracksStreamsDto
}