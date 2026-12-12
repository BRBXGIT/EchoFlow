package com.brbx.data.repository

import com.brbx.data.common.toDomain
import com.brbx.data.handler.NetworkResponseHandler
import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.User
import com.brbx.domain.model.common.success
import com.brbx.network.api.ScUserProfileApi

internal class ScUserProfileRepositoryImpl(
    private val userApi: ScUserProfileApi,
    private val handler: NetworkResponseHandler,
) : ScUserProfileRepository {
    private var cached: User? = null
    
    override suspend fun getUser(): RequestResult<User> =
        cached?.let(::success) ?: handler.handle {
            userApi.getUser().toDomain().also { cached = it }
        }
}