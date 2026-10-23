package com.brbx.data.resolver

import com.brbx.data.common.NetworkConstants
import com.brbx.data.datasource.AuthTokenDataSource
import com.brbx.data.loader.TrackStreamsLoader
import com.brbx.data.repository.AuthRepository
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.common. success
import com.brbx.domain.model.enums.RequestException
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

internal data class VlcPlayableMedia(
    val url: String,
    val options: List<String>,
)

internal interface VlcMediaResolver {
    suspend fun resolveMedia(urn: String, startTimeMs: Long = 0L): RequestResult<VlcPlayableMedia>
}

internal class VlcMediaResolverImpl(
    private val streamsLoader: TrackStreamsLoader,
    private val tokensSource: AuthTokenDataSource,
    private val authRepository: AuthRepository,
    private val redirectResolver: UrlRedirectResolver,
) : VlcMediaResolver {

    override suspend fun resolveMedia(
        urn: String,
        startTimeMs: Long,
    ): RequestResult<VlcPlayableMedia> =
        attemptResolve(urn, startTimeMs).fold(
            onSuccess = ::success,
            onException = { exception ->
                if (exception == RequestException.Unauthorized) {
                    refreshTokensAndRetry(urn, startTimeMs)
                } else {
                    RequestResult.Exception(exception)
                }
            },
        )

    private suspend fun attemptResolve(
        urn: String,
        startTimeMs: Long,
    ): RequestResult<VlcPlayableMedia> {
        val rawStreamUrl = streamsLoader.load(urn).fold(
            onException = { return failure(it) },
            onSuccess = { it },
        )

        val token = getAuthToken()

        val playableUrl = redirectResolver.resolve(rawStreamUrl, token).fold(
            onException = { return failure(it) },
            onSuccess = { it },
        )

        val options = buildList {
            if (!token.isNullOrBlank()) {
                add(":http-custom-headers=${NetworkConstants.AuthHeader}: ${NetworkConstants.bearerAuth(token)}\r\n")
            }
            if (startTimeMs > 0L) {
                add(":start-time=${startTimeMs / 1000}")
            }
        }

        return success(VlcPlayableMedia(url = playableUrl, options = options))
    }

    private suspend fun refreshTokensAndRetry(
        urn: String,
        startTimeMs: Long,
    ): RequestResult<VlcPlayableMedia> =
        authRepository.refreshTokens().fold(
            onException = { failure(it) },
            onSuccess = { attemptResolve(urn, startTimeMs) },
        )

    private suspend fun getAuthToken(): String? =
        tokensSource.tokens.firstOrNull()?.access
            ?: runCatching {
                withTimeoutOrNull(TokenFetchTimeoutMs.milliseconds) {
                    tokensSource.tokens.filterNotNull().first().access
                }
            }.getOrNull()

    private companion object {
        private const val TokenFetchTimeoutMs = 2000L
    }
}