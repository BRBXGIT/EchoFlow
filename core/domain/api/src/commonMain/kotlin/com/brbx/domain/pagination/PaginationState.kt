package com.brbx.domain.pagination

import com.brbx.domain.model.enums.RequestError

data class PaginationState<T>(
    val items: List<T> = emptyList(),
    val error: RequestError? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val endReached: Boolean = false
)