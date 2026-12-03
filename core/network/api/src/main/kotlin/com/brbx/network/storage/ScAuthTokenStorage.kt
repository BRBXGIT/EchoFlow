package com.brbx.network.storage

import com.brbx.network.model.auth.ScAuthTokensDto

interface ScAuthTokenStorage {
    suspend fun getTokens(): ScAuthTokensDto

    suspend fun setTokens(tokens: ScAuthTokensDto)

    suspend fun clearTokens()
}
