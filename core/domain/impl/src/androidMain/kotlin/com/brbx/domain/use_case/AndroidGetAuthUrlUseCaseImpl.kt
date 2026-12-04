package com.brbx.domain.use_case

import com.brbx.data.builder.ScAuthUrlBuilder

internal class AndroidGetAuthUrlUseCaseImpl(
    private val builder: ScAuthUrlBuilder,
) : GetAuthUrlUseCase {
    override fun invoke(): String =
        builder.buildUrl()
}
