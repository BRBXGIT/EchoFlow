package com.brbx.network.client

import com.brbx.network.client.base.BaseApiClientProvider
import com.brbx.network.client.base.setupApiClient

internal interface ScAuthApiClientProvider : BaseApiClientProvider

internal class ScAuthApiClientProviderImpl : ScAuthApiClientProvider {

    override val client by setupApiClient(BaseUrl)

    private companion object {
        const val BaseUrl: String = "https://secure.soundcloud.com/"
    }
}