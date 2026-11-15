package com.brbx.domain.model

import com.brbx.domain.model.common.User

data class Comment(
    val body: String,
    val timestamp: Long,
    val user: User,
)
