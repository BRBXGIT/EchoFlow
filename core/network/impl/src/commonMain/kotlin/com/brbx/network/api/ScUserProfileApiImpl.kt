package com.brbx.network.api

import com.brbx.network.client.ScApiClientProvider
import com.brbx.network.model.common.ScUserDto
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class ScUserProfileApiImpl(
    private val clientProvider: ScApiClientProvider,
) : ScUserProfileApi {
    override suspend fun getUser(): ScUserDto =
        clientProvider.client.get(MeEndPoint).body()

    private companion object {
        const val MeEndPoint = "/me"
    }
}