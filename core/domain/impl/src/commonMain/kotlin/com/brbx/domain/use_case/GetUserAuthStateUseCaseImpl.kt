package com.brbx.domain.use_case

import com.brbx.data.repository.ScAuthRepository
import com.brbx.domain.model.enums.UserAuthState
import kotlinx.coroutines.flow.Flow

internal class GetUserAuthStateUseCaseImpl(
    private val repository: ScAuthRepository,
) : GetUserAuthStateUseCase {
    override fun invoke(): Flow<UserAuthState> =
        repository.userAuthState
}
