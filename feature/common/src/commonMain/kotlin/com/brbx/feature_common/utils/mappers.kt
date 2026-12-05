package com.brbx.feature_common.utils

import com.brbx.domain.model.enums.RequestError
import echoflow.feature.common.generated.resources.Res
import echoflow.feature.common.generated.resources.error_conflict
import echoflow.feature.common.generated.resources.error_csrf_attack
import echoflow.feature.common.generated.resources.error_no_internet
import echoflow.feature.common.generated.resources.error_payload_too_large
import echoflow.feature.common.generated.resources.error_request_timeout
import echoflow.feature.common.generated.resources.error_server
import echoflow.feature.common.generated.resources.error_too_many_requests
import echoflow.feature.common.generated.resources.error_unauthorized
import echoflow.feature.common.generated.resources.error_unknown
import echoflow.feature.common.generated.resources.error_not_found
import org.jetbrains.compose.resources.StringResource

fun RequestError.asRes(): StringResource =
    when (this) {
        RequestError.Conflict -> Res.string.error_conflict
        RequestError.NotFound -> Res.string.error_not_found
        RequestError.TooManyRequests -> Res.string.error_too_many_requests
        RequestError.PayloadTooLarge -> Res.string.error_payload_too_large
        RequestError.ServerError -> Res.string.error_server
        RequestError.Unauthorized -> Res.string.error_unauthorized
        RequestError.RequestTimeout -> Res.string.error_request_timeout
        RequestError.Internet -> Res.string.error_no_internet
        RequestError.Unknown -> Res.string.error_unknown
        RequestError.CsrfAttack -> Res.string.error_csrf_attack
    }
