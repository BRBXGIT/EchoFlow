package com.brbx.network.api

import com.brbx.core.network.impl.ScAuthConfig
import com.brbx.network.client.ScAuthApiClientProvider
import com.brbx.network.model.auth.ScAuthRequestDto
import com.brbx.network.model.auth.ScAuthResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.http.Parameters
import com.brbx.network.utils.parametersOfNotNull

internal class ScAuthApiImpl(
    private val clientProvider: ScAuthApiClientProvider,
) : ScAuthApi {

    override suspend fun exchangeCode(authRequest: ScAuthRequestDto): ScAuthResponseDto =
        postTokenForm(parameters = authRequest.toFormParameters())

    override suspend fun refreshTokens(refreshToken: String): ScAuthResponseDto =
        postTokenForm(parameters = refreshForm(refreshToken))

    private suspend fun postTokenForm(parameters: Parameters): ScAuthResponseDto =
        clientProvider.client.submitForm(
            url = TokenEndpoint,
            formParameters = parameters,
        ).body()

    private fun ScAuthRequestDto.toFormParameters(): Parameters = parametersOfNotNull(
        "code" to code,
        "code_verifier" to codeVerifier,
        "client_id" to clientId,
        "client_secret" to clientSecret,
        "redirect_uri" to redirectUri,
        "grant_type" to grantType,
    )

    private fun refreshForm(refreshToken: String): Parameters = parametersOfNotNull(
        "grant_type" to ScAuthConfig.refreshGrantType,
        "client_id" to ScAuthConfig.clientId,
        "client_secret" to ScAuthConfig.clientSecret,
        "refresh_token" to refreshToken,
    )

    private companion object {
        const val TokenEndpoint = "oauth/token"
    }
}