package com.brbx.data.repository

import com.brbx.data.datasource.ScAuthTokenSource
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.domain.model.auth.AuthTokens
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common.success
import com.brbx.domain.model.enums.RequestError
import com.brbx.domain.model.enums.UserAuthState
import com.brbx.network.api.ScAuthApi
import com.brbx.network.model.auth.ScAuthRequestDto
import com.brbx.network.model.auth.ScAuthResponseDto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal class ScAuthRepositoryImpl(
    private val scAuthTokenSource: ScAuthTokenSource,
    private val scAuthApi: ScAuthApi,
    private val handler: NetworkResponseHandler,
) : ScAuthRepository {

    override val userAuthState = scAuthTokenSource.tokens.map { tokens ->
        if (tokens == null) {
            UserAuthState.Unauthorized
        } else {
            UserAuthState.Authorized
        }
    }

    override suspend fun authenticate(code: String, verifier: String): RequestResult<Unit> {
        val dto = ScAuthRequestDto(
            code = code,
            codeVerifier = verifier,
        )
        return handler.handle { scAuthApi.exchangeCode(authRequest = dto).toDomain() }
            .fold(
                onError = ::failure,
                onSuccess = { tokens ->
                    scAuthTokenSource.saveTokens(AuthTokens(tokens.access, tokens.refresh))
                    success(Unit)
                },
            )
    }

    override suspend fun refreshTokens(): RequestResult<Unit> {
        val tokens = scAuthTokenSource.tokens.first()
        return if (tokens == null) {
            failure(error = RequestError.Unknown)
        } else {
            handler.handle { scAuthApi.refreshTokens(tokens.refresh).toDomain() }.fold(
                onSuccess = { newTokens ->
                    scAuthTokenSource.saveTokens(newTokens)
                    success(Unit)
                },
                onError = ::failure,
            )
        }
    }

    private fun ScAuthResponseDto.toDomain() =
        AuthTokens(
            access = accessToken,
            refresh = refreshToken,
        )
}
