package com.brbx.network.constants

object ScAuthRedirects {
    const val AndroidRedirectScheme = "https"
    const val AndroidRedirectHost = "echoflow-e6849.web.app"
    const val AndroidRedirectUri = "$AndroidRedirectScheme://$AndroidRedirectHost/"

    const val JvmScheme = "http"
    const val JvmHost = "localhost"
    const val JvmPort = 53999
    const val JvmPath = "/callback"
    const val JvmRedirectUri = "$JvmScheme://$JvmHost:$JvmPort$JvmPath"
}
