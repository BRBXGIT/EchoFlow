package com.brbx.data.resolver

import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.common.success
import com.brbx.domain.model.enums.RequestError
import com.brbx.network.constants.NetworkConstants
import com.brbx.network.constants.NetworkHosts
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI

internal interface UrlRedirectResolver {
    suspend fun resolve(initialUrl: String, token: String?): RequestResult<String>
}

internal class UrlRedirectResolverImpl(
    private val dispatcherIo: CoroutineDispatcher,
) : UrlRedirectResolver {

    override suspend fun resolve(
        initialUrl: String,
        token: String?,
    ): RequestResult<String> = withContext(dispatcherIo) {
        var currentUrl = initialUrl
        var redirects = 0

        while (redirects < MAX_REDIRECTS) {
            when (val stepResult = executeStep(currentUrl, token)) {
                is RequestResult.Error -> return@withContext stepResult
                is RequestResult.Success -> {
                    val nextUrl = stepResult.value
                    if (nextUrl == currentUrl || ! nextUrl.isSoundCloudApiDomain()) {
                        return@withContext success(nextUrl)
                    }
                    currentUrl = nextUrl
                    redirects++
                }
            }
        }
        success(currentUrl)
    }

    private fun executeStep(url: String, token: String?): RequestResult<String> = runCatching {
        val connection = (URI.create(url).toURL().openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            requestMethod = HttpMethod.Get.value
            connectTimeout = HTTP_TIMEOUT_MS
            readTimeout = HTTP_TIMEOUT_MS
            setRequestProperty(HttpHeaders.UserAgent, NetworkConstants.UserAgent)
            if (!token.isNullOrBlank()) {
                setRequestProperty(HttpHeaders.Authorization, NetworkConstants.bearerAuth(token))
            }
        }

        try {
            when (connection.responseCode) {
                HttpURLConnection.HTTP_UNAUTHORIZED -> failure(RequestError.Unauthorized)
                in 300..399 -> {
                    val location = connection.getHeaderField(HttpHeaders.Location)
                    success(if (!location.isNullOrBlank()) location else url)
                }
                else -> success(url)
            }
        } finally {
            connection.disconnect()
        }
    }.getOrElse { failure(RequestError.Internet) }

    private fun String.isSoundCloudApiDomain(): Boolean =
        contains(NetworkHosts.SoundCloudApiHost)

    private companion object {
        private const val HTTP_TIMEOUT_MS = 5000
        private const val MAX_REDIRECTS = 3
    }
}