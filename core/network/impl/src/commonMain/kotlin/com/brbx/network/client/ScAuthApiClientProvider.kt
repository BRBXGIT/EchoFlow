package com.brbx.network.client

import com.brbx.network.client.base.BaseApiClientProvider
import com.brbx.network.client.base.setupApiClient
import com.brbx.network.constants.NetworkHosts

internal interface ScAuthApiClientProvider : BaseApiClientProvider

internal class ScAuthApiClientProviderImpl : ScAuthApiClientProvider {

    override val client by setupApiClient(NetworkHosts.SoundCloudAuthBaseUrl)
}