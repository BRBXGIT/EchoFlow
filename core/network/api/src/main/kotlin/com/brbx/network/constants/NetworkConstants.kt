package com.brbx.network.constants

object NetworkConstants {
    const val UserAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36" // TODO Maybe change to something like "EchoFlow/1.0"

    private const val BearerPrefix = "Bearer "
    fun bearerAuth(token: String): String = "$BearerPrefix$token"
}