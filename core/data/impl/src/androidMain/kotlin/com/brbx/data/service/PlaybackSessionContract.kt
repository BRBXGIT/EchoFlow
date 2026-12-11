package com.brbx.data.service

import android.net.Uri
import android.os.Bundle
import com.brbx.core.common.api.TopLevelConfig
import com.brbx.domain.model.enums.RequestError

internal object PlaybackSessionContract {
    const val TrackScheme = "echoflow-track"
    const val ErrorExtraKey = "${TopLevelConfig.applicationId}.extra.REQUEST_ERROR"

    private const val SchemeSeparator = "://"

    fun trackUriString(urn: String): String = "$TrackScheme$SchemeSeparator$urn"

    fun extractTrackUrn(uri: Uri): String? = uri
        .takeIf { it.scheme == TrackScheme }
        ?.toString()
        ?.substringAfter(SchemeSeparator)
        ?.takeIf { it.isNotBlank() }
}

internal fun RequestError?.toSessionExtras(): Bundle = Bundle().apply {
    this@toSessionExtras?.let { error ->
        putString(PlaybackSessionContract.ErrorExtraKey, error.name)
    }
}

internal fun Bundle.toRequestError(): RequestError? =
    getString(PlaybackSessionContract.ErrorExtraKey)?.let(RequestError::valueOf)
