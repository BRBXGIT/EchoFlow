package com.brbx.domain.use_case

import com.brbx.domain.model.PlayerState
import kotlinx.coroutines.flow.Flow

fun interface GetPlayerStateUseCase {
    operator fun invoke(): Flow<PlayerState>
}
