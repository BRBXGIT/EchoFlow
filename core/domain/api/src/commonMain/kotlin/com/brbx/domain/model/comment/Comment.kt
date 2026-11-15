package com.brbx.domain.model.comment

import com.brbx.domain.model.common.User

data class Comment(
    val body: String,
    val timestamp: String,
    val user: User,
)
