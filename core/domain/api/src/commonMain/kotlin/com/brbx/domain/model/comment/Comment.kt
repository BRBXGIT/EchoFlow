package com.brbx.domain.model.comment

import com.brbx.domain.model.common.User

data class Comment(
    val urn: String,
    val body: String,
    val timestamp: Long,
    val user: User,
)
