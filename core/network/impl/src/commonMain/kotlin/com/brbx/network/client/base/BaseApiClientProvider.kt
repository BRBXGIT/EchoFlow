package com.brbx.network.client.base

import io.ktor.client.HttpClient

internal interface BaseApiClientProvider {

    val client: HttpClient
}