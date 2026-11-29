package com.brbx.domain.model.common

import com.brbx.domain.model.enums.RequestError

sealed interface RequestResult<out T> {
    @JvmInline value class Success<out T>(val value: T) : RequestResult<T>

    @JvmInline value class Error(val value: RequestError) : RequestResult<Nothing>
}

inline infix fun <T> RequestResult<T>.onSuccess(
    action: (T) -> Unit
): RequestResult<T> {
    if (this is RequestResult.Success) {
        action(this.value)
    }
    return this
}

inline infix fun <T> RequestResult<T>.onError(
    action: (RequestError) -> Unit
): RequestResult<T> {
    if (this is RequestResult.Error) {
        action(this.value)
    }
    return this
}

fun <T> success(value: T): RequestResult<T> = RequestResult.Success(value)
fun failure(error: RequestError): RequestResult<Nothing> = RequestResult.Error(error)

fun <T> T.asSuccess(): RequestResult<T> = RequestResult.Success(value = this)
fun RequestError.asFailure(): RequestResult<Nothing> = RequestResult.Error(this)

inline infix fun <T, R> RequestResult<T>.map(transform: (T) -> R): RequestResult<R> {
    return when (this) {
        is RequestResult.Success -> RequestResult.Success(transform(this.value))
        is RequestResult.Error -> this
    }
}

inline infix fun <T, R> RequestResult<T>.flatMap(transform: (T) -> RequestResult<R>): RequestResult<R> {
    return when (this) {
        is RequestResult.Success -> transform(this.value)
        is RequestResult.Error -> this
    }
}

inline fun <T, R> RequestResult<T>.fold(
    onSuccess: (T) -> R,
    onError: (RequestError) -> R
): R =
    when (this) {
        is RequestResult.Success -> onSuccess(this.value)
        is RequestResult.Error -> onError(this.value)
    }

suspend inline fun <T, R> RequestResult<T>.foldSuspend(
    onSuccess: suspend (T) -> R,
    onError: suspend (RequestError) -> R
): R =
    when (this) {
        is RequestResult.Success -> onSuccess(this.value)
        is RequestResult.Error -> onError(this.value)
    }