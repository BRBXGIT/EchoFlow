package com.brbx.network.api

import com.brbx.network.model.auth.ScAuthRequestDto
import com.brbx.network.model.auth.ScAuthResponseDto

interface ScAuthApi {
    suspend fun exchangeCode(authRequest: ScAuthRequestDto): ScAuthResponseDto

    suspend fun refreshTokens(refreshToken: String): ScAuthResponseDto
}