package com.brbx.network.model.auth

import com.brbx.core.network.api.ScAuthConfig

data class ScAuthRequestDto(
    val code: String,
    val codeVerifier: String,
    val clientId: String = ScAuthConfig.clientId,
    val clientSecret: String = ScAuthConfig.clientSecret,
    val redirectUri: String = ScAuthConfig.androidRedirectUri,
    val grantType: String = ScAuthConfig.authGrantType,
)