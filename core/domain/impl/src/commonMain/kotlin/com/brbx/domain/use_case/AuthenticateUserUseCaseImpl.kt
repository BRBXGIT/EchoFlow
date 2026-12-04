package com.brbx.domain.use_case

import com.brbx.data.builder.ScAuthUrlBuilder
import com.brbx.data.handler.ScAuthCallbackHandler
import com.brbx.data.repository.ScAuthRepository
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.failure
import com.brbx.domain.model.enums.RequestError

internal class AuthenticateUserUseCaseImpl(
    private val scAuthCallbackHandler: ScAuthCallbackHandler,
    private val scAuthUrlBuilder: ScAuthUrlBuilder,
    private val scAuthRepository: ScAuthRepository,
) : AuthenticateUserUseCase {
    override suspend fun invoke(rawUri: String): RequestResult<Unit> {
        val deeplinkPayload = scAuthCallbackHandler.handle(rawUri)
            ?: return failure(error = RequestError.Unknown)

        val savedState = scAuthUrlBuilder.currentState
        val savedVerifier = scAuthUrlBuilder.currentCodeVerifier

        if (deeplinkPayload.state != savedState) {
            scAuthUrlBuilder.clear()
            return failure(error = RequestError.CsrfAttack)
        }

        return savedVerifier?.let { verifier ->
            scAuthRepository.authenticate(deeplinkPayload.code, verifier)
                .also { scAuthUrlBuilder.clear() }
        } ?: failure(error = RequestError.Unknown).also { scAuthUrlBuilder.clear() }
    }
}
