package com.brbx.network.client

import com.brbx.network.client.base.BaseApiClientProvider
import com.brbx.network.client.base.setupApiClient

internal interface LrclibApiClientProvider : BaseApiClientProvider

internal class LrclibApiClientProviderImpl : LrclibApiClientProvider {

    override val client by setupApiClient(BaseUrl)

    private companion object {
        const val BaseUrl: String = "https://lrclib.net/"
    }
}