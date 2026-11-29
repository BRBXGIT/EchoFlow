package com.brbx.feature_common.view_model

import androidx.compose.material3.SnackbarDuration
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.onError
import com.brbx.domain.model.enums.RequestError
import com.brbx.feature_common.utils.asRes
import com.brbx.feature_common.utils.raw
import com.brbx.feature_common.utils.resource
import com.brbx.mvi_core.helpers.postEffect

fun EchoFlowIntentDelegate<*, *, *>.sendRetrySnackbar(
    e: RequestError,
    duration: SnackbarDuration = SnackbarDuration.Indefinite,
    dismissable: Boolean = false,
    callback: suspend () -> Unit,
) =
    postEffect(
        EchoFlowEffect.Snackbar(
            dismissable = dismissable,
            text = resource(e.asRes()),
            duration = duration,
            action = EchoFlowEffect.Snackbar.Action(
                text = raw("Retry"),
                onClick = callback,
            ),
        )
    )

context(delegate: EchoFlowIntentDelegate<*, *, *>)
infix fun <T> RequestResult<T>.onErrorWithSnackbar(
    onRetry: suspend () -> Unit,
): RequestResult<T> = onError { e ->
    delegate.sendRetrySnackbar(e, callback = onRetry)
}