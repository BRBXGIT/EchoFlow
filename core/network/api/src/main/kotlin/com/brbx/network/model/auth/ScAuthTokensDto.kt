package com.brbx.network.model.auth

data class ScAuthTokensDto(
    val access: String,
    val refresh: String,
)
