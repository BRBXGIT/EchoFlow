package com.brbx.network.model.comment

import kotlinx.serialization.Serializable

@Serializable
data class ScCommentRequestDto(
    val comment: Comment,
) {
    @Serializable
    data class Comment(
        val body: String,
        val timestamp: Long,
    )
}