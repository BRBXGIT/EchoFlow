package com.brbx.data.common

internal object NetworkConstants {
    const val SoundcloudV1ApiEndDomain = "api.soundcloud.com"

    const val GetMethod = "GET"

    const val AuthHeader = "Authorization"
    const val UserAgentHeader = "User-Agent"

    const val UserAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    fun bearerAuth(token: String) =
        "Bearer $token"
}
