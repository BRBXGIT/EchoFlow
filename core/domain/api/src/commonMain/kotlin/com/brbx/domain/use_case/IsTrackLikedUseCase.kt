package com.brbx.domain.use_case

import com.brbx.domain.model.common.RequestResult
import kotlinx.coroutines.flow.Flow

fun interface IsTrackLikedUseCase {
    operator fun invoke(urn: String): Flow<RequestResult<Boolean>>
}