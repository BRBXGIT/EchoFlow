package com.brbx.network.api

import com.brbx.network.model.common.ScUserDto

interface ScUserProfileApi {

    suspend fun getUser(): ScUserDto
}