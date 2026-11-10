package com.brbx.domain.use_case

import com.brbx.domain.model.common.RequestResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

fun interface GetTrackLikesIdsUseCase {
    operator fun invoke(): RequestResult<Flow<Set<Long>>>
}