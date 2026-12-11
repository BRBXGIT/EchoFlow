package com.brbx.data.builder

import com.brbx.core.network.api.ScAuthConfig
import com.brbx.network.constants.ScAuthRedirects
import com.brbx.network.constants.ScOAuthContract

internal expect fun ScAuthUrlBuilderImpl.platformState(state: String): String

internal class ScAuthUrlBuilderImpl(
    private val pkceGenerator: PkceGenerator,
) : ScAuthUrlBuilder {
    private var cachedUrl: String? = null

    override var currentCodeVerifier: String? = null
        private set
    override var currentState: String? = null
        private set

    override fun buildUrl(): String = cachedUrl ?: generateUrl().also { cachedUrl = it }

    override fun clear() {
        cachedUrl = null
        currentCodeVerifier = null
        currentState = null
    }

    private fun generateUrl(): String = run {
        val state = pkceGenerator.generateRandomString()
        val codeVerifier = pkceGenerator.generateRandomString(length = VERIFIER_LENGTH)
        val codeChallenge = pkceGenerator.generateCodeChallenge(codeVerifier)

        currentCodeVerifier = codeVerifier
        currentState = platformState(state)

        buildString {
            append(ScOAuthContract.AuthorizeUrl)
            append("?${ScOAuthContract.ParamClientId}=${ScAuthConfig.clientId}")
            append("&${ScOAuthContract.ParamRedirectUri}=${ScAuthRedirects.AndroidRedirectUri}")
            append("&${ScOAuthContract.ParamResponseType}=${ScOAuthContract.ResponseTypeCode}")
            append("&${ScOAuthContract.ParamCodeChallengeMethod}=${ScOAuthContract.CodeChallengeMethodS256}")
            append("&${ScOAuthContract.ParamCodeChallenge}=$codeChallenge")
            append("&${ScOAuthContract.ParamState}=$currentState")
        }
    }

    private companion object {
        const val VERIFIER_LENGTH = 64
    }
}
