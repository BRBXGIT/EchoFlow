package com.brbx.network.model

import com.brbx.network.model.common.UserDto
import kotlinx.serialization.Serializable

@Serializable
data class CommentDto(
    val body: String,
    val timestamp: Long,
    val user: UserDto,
)
