package com.brbx.domain.use_case

import com.brbx.domain.model.common.RequestResult
import kotlinx.coroutines.flow.StateFlow

fun interface FetchTrackLikesUrnsUseCase {
    operator fun invoke(): RequestResult<StateFlow<Set<String>>>
}