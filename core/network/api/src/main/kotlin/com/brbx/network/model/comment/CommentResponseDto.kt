package com.brbx.network.model.comment

import com.brbx.network.model.common.UserDto
import kotlinx.serialization.Serializable

@Serializable
data class CommentResponseDto(
    val body: String,
    val timestamp: String,
    val user: UserDto,
)
