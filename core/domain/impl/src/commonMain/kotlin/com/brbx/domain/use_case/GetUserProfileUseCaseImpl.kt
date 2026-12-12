package com.brbx.domain.use_case

import com.brbx.data.repository.ScUserProfileRepository
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.User

internal class GetUserProfileUseCaseImpl(
    private val repository: ScUserProfileRepository,
) : GetUserProfileUseCase {
    override suspend fun invoke(): RequestResult<User> = repository.getUser()
}