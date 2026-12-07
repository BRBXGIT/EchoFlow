package com.brbx.network.model.common

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScTrackDto(
    val urn: String,
    val title: String,
    val description: String? = null,
    val access: String,
    @SerialName("artwork_url") val artworkUrl: String? = null,
    @SerialName("duration") val durationMs: Long? = null,
    val streamable: Boolean = false,
    val user: ScUserDto? = null,
)