package com.brbx.data.handler

import com.brbx.core.data.impl.ScAuthConfig
import com.brbx.domain.model.auth.AuthCallbackPayload
import io.ktor.http.Url

internal class ScAuthCallbackHandlerImpl : ScAuthCallbackHandler {
    override fun handle(rawUri: String): AuthCallbackPayload? {
        val jvmUri = "${ScAuthConfig.jvmScheme}${ScAuthConfig.jvmHost}:${ScAuthConfig.jvmPort}${ScAuthConfig.jvmPath}"
        val isUriCorrect = rawUri.startsWith(prefix = ScAuthConfig.androidRedirectUri)
                || rawUri.startsWith(prefix = jvmUri)
        if (!isUriCorrect) return null

        val url = Url(urlString = rawUri)
        val code = url.parameters[code]
        val state = url.parameters[state]

        return if (code != null && state != null) {
            AuthCallbackPayload(code = code, state = state)
        } else null
    }

    private companion object {
        const val code = "code"
        const val state = "state"
    }
}
