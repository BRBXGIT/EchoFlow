package com.brbx.data.repository

import com.brbx.domain.model.enums.UserAuthState
import com.brbx.domain.model.common.RequestResult
import kotlinx.coroutines.flow.Flow

interface ScAuthRepository {
    val userAuthState: Flow<UserAuthState>

    suspend fun authenticate(code: String, verifier: String): RequestResult<Unit>

    suspend fun refreshTokens(): RequestResult<Unit>
}
