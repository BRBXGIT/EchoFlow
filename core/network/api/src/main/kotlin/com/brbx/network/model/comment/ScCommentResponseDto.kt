package com.brbx.network.model.comment

import com.brbx.network.model.common.ScUserDto
import kotlinx.serialization.Serializable

@Serializable
data class ScCommentResponseDto(
    val urn: String,
    val body: String,
    val timestamp: Long,
    val user: ScUserDto,
)
