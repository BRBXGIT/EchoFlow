package com.brbx.domain.use_case

import com.brbx.domain.model.common.RequestResult

fun interface ToggleTrackLikeUseCase {
    suspend operator fun invoke(urn: String): RequestResult<Unit>
}