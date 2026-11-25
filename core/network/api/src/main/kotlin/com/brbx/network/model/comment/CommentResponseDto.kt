package com.brbx.network.model.comment

import com.brbx.network.model.common.UserDto
import kotlinx.serialization.Serializable

@Serializable
data class CommentResponseDto(
    val urn: String,
    val body: String,
    val timestamp: Long,
    val user: UserDto,
)
