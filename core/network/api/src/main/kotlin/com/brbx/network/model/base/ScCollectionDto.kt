package com.brbx.network.model.base

import kotlinx.serialization.Serializable

@Serializable
data class ScCollectionDto<T>(
    val collection: List<T>
)
