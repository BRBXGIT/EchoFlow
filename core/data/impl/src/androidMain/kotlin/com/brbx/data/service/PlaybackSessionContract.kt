package com.brbx.data.service

import android.os.Bundle
import com.brbx.domain.model.enums.RequestError

internal object PlaybackSessionContract {
    const val TrackScheme = "echoflow-track"
    const val ErrorExtraKey = "com.brbx.echoflow.extra.REQUEST_ERROR"

    fun trackUriString(urn: String): String = "$TrackScheme://$urn"
}

internal fun RequestError?.toSessionExtras(): Bundle = Bundle().apply {
    this@toSessionExtras?.let { error ->
        putString(PlaybackSessionContract.ErrorExtraKey, error.name)
    }
}

internal fun Bundle.toRequestError(): RequestError? =
    getString(PlaybackSessionContract.ErrorExtraKey)?.let(RequestError::valueOf)
