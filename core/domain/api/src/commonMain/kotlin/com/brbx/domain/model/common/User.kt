package com.brbx.domain.model.common

data class User(
    val urn: String,
    val name: String,
    val avatarUrl: String?,
    val permalink: String,
)
