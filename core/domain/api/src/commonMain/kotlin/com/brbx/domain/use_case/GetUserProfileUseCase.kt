package com.brbx.domain.use_case

import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.User

fun interface GetUserProfileUseCase {
    suspend operator fun invoke(): RequestResult<User>
}