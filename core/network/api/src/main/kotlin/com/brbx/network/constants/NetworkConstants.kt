package com.brbx.network.constants

object NetworkHosts {
    const val SoundCloudApiHost = "api.soundcloud.com"
    const val SoundCloudApiBaseUrl = "https://$SoundCloudApiHost/"

    const val SoundCloudAuthHost = "secure.soundcloud.com"
    const val SoundCloudAuthBaseUrl = "https://$SoundCloudAuthHost/"

    const val LrclibHost = "lrclib.net"
    const val LrclibBaseUrl = "https://$LrclibHost/"
}

object NetworkConstants {
    const val UserAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36" // TODO Maybe change to something like "EchoFlow/1.0"

    private const val BearerPrefix = "Bearer "
    fun bearerAuth(token: String): String = "$BearerPrefix$token"
}
