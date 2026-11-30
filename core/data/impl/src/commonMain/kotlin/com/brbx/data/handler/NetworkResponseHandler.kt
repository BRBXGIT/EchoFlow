package com.brbx.data.handler

import com.brbx.data.common.toRequestError
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.enums.RequestError
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException

internal interface NetworkResponseHandler {
    suspend fun <T> handle(call: suspend () -> T): RequestResult<T>
}

internal class NetworkResponseHandlerImpl : NetworkResponseHandler {
    override suspend fun <T> handle(call: suspend () -> T): RequestResult<T> =
        try {
            val result = call()
            RequestResult.Success(value = result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ClientRequestException) {
            val requestError = e.response.status.value.toRequestError()
            RequestResult.Error(requestError)
        } catch (_: ServerResponseException) {
            RequestResult.Error(RequestError.ServerError)
        } catch (_: HttpRequestTimeoutException) {
            RequestResult.Error(RequestError.RequestTimeout)
        } catch (_: IOException) {
            RequestResult.Error(RequestError.Internet)
        }  catch (_: Exception) {
            RequestResult.Error(RequestError.Unknown)
        }
}