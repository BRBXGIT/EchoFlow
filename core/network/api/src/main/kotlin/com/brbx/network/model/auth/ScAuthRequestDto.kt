package com.brbx.network.model.auth

import com.brbx.core.network.api.ScAuthConfig
import com.brbx.network.constants.ScAuthRedirects
import com.brbx.network.constants.ScOAuthContract

data class ScAuthRequestDto(
    val code: String,
    val codeVerifier: String,
    val clientId: String = ScAuthConfig.clientId,
    val clientSecret: String = ScAuthConfig.clientSecret,
    val redirectUri: String = ScAuthRedirects.AndroidRedirectUri,
    val grantType: String = ScOAuthContract.GrantTypeAuthorizationCode,
)