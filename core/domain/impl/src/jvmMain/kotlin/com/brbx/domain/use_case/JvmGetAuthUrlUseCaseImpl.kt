package com.brbx.domain.use_case

import com.brbx.data.builder.ScAuthUrlBuilder
import com.brbx.data.repository.AuthServerRepository

internal class JvmGetAuthUrlUseCaseImpl(
    private val builder: ScAuthUrlBuilder,
    private val serverRepository: AuthServerRepository,
) : GetAuthUrlUseCase {
    override fun invoke(): String {
        serverRepository.openServer()
        return builder.buildUrl()
    }
}
