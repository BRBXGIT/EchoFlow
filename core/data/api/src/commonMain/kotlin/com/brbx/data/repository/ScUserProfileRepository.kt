package com.brbx.data.repository

import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.User

interface ScUserProfileRepository {
    suspend fun getUser(): RequestResult<User>
}