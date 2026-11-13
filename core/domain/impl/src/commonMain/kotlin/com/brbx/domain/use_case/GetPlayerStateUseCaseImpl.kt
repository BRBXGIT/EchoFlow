package com.brbx.domain.use_case

import com.brbx.data.controller.PlayerController
import com.brbx.domain.model.PlayerState
import kotlinx.coroutines.flow.Flow

internal class GetPlayerStateUseCaseImpl(
    private val playerController: PlayerController,
) : GetPlayerStateUseCase {
    override fun invoke(): Flow<PlayerState> = playerController.playerState
}
