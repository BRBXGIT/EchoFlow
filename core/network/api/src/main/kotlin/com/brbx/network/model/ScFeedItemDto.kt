package com.brbx.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScFeedItemDto<T>(
    val type: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    val origin: T? = null,
)
