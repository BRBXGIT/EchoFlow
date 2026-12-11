package com.brbx.network.constants

import com.brbx.core.network.api.TopLevelConfig

object NetworkConstants {
    const val UserAgent = "${TopLevelConfig.appName}/${TopLevelConfig.versionName}"

    private const val BearerPrefix = "Bearer "
    fun bearerAuth(token: String): String = "$BearerPrefix$token"
}
