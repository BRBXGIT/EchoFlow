package com.brbx.domain.use_case

import com.brbx.domain.model.common.RequestResult

fun interface IsTrackLikedUseCase {
    operator fun invoke(urn: String): RequestResult<Boolean>
}