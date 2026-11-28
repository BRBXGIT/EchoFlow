package com.brbx.network.model.comment

import kotlinx.serialization.Serializable

@Serializable
data class CommentRequestDto(
    val comment: Comment
) {
    @Serializable
    data class Comment(
        val body: String,
        val timestamp: String,
    )
}