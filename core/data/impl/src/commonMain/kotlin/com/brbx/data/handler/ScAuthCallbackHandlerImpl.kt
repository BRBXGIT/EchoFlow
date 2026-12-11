package com.brbx.data.handler

import com.brbx.domain.model.auth.AuthCallbackPayload
import com.brbx.network.constants.ScAuthRedirects
import com.brbx.network.constants.ScOAuthContract
import io.ktor.http.Url

internal class ScAuthCallbackHandlerImpl : ScAuthCallbackHandler {
    override fun handle(rawUri: String): AuthCallbackPayload? {
        val isUriCorrect = rawUri.startsWith(prefix = ScAuthRedirects.AndroidRedirectUri) ||
            rawUri.startsWith(prefix = ScAuthRedirects.JvmRedirectUri)
        if (!isUriCorrect) return null

        val url = Url(urlString = rawUri)
        val code = url.parameters[ScOAuthContract.ParamCode]
        val state = url.parameters[ScOAuthContract.ParamState]

        return if (code != null && state != null) {
            AuthCallbackPayload(code = code, state = state)
        } else null
    }
}
