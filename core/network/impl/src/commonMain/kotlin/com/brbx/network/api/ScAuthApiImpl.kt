package com.brbx.network.api

import com.brbx.core.network.impl.ScAuthConfig
import com.brbx.network.client.ScAuthApiClientProvider
import com.brbx.network.constants.ScOAuthContract
import com.brbx.network.model.auth.ScAuthRequestDto
import com.brbx.network.model.auth.ScAuthResponseDto
import com.brbx.network.utils.parametersOfNotNull
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.http.Parameters

internal class ScAuthApiImpl(
    private val clientProvider: ScAuthApiClientProvider,
) : ScAuthApi {

    override suspend fun exchangeCode(authRequest: ScAuthRequestDto): ScAuthResponseDto =
        postTokenForm(parameters = authRequest.toFormParameters())

    override suspend fun refreshTokens(refreshToken: String): ScAuthResponseDto =
        postTokenForm(parameters = refreshForm(refreshToken))

    private suspend fun postTokenForm(parameters: Parameters): ScAuthResponseDto =
        clientProvider.client.submitForm(
            url = ScOAuthContract.TokenEndpoint,
            formParameters = parameters,
        ).body()

    private fun ScAuthRequestDto.toFormParameters(): Parameters = parametersOfNotNull(
        ScOAuthContract.ParamCode to code,
        ScOAuthContract.ParamCodeVerifier to codeVerifier,
        ScOAuthContract.ParamClientId to clientId,
        ScOAuthContract.ParamClientSecret to clientSecret,
        ScOAuthContract.ParamRedirectUri to redirectUri,
        ScOAuthContract.ParamGrantType to grantType,
    )

    private fun refreshForm(refreshToken: String): Parameters = parametersOfNotNull(
        ScOAuthContract.ParamGrantType to ScOAuthContract.GrantTypeRefreshToken,
        ScOAuthContract.ParamClientId to ScAuthConfig.clientId,
        ScOAuthContract.ParamClientSecret to ScAuthConfig.clientSecret,
        ScOAuthContract.ParamRefreshToken to refreshToken,
    )
}