package com.brbx.data.handler

import com.brbx.domain.model.auth.AuthCallbackPayload

interface ScAuthCallbackHandler {
    fun handle(rawUri: String): AuthCallbackPayload?
}
