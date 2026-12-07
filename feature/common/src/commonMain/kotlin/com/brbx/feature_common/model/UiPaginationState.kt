package com.brbx.feature_common.model

import androidx.compose.runtime.Immutable
import com.brbx.design_system.components.containers.PaginatedLazyColumnState
import com.brbx.domain.model.enums.RequestError
import com.brbx.domain.pagination.PaginationState
import com.brbx.feature_common.utils.asRes
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Immutable
data class UiPaginationState<T>(
    val items: ImmutableList<T> = persistentListOf(),
    val error: RequestError? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val endReached: Boolean = false,
) {
    val isLoadingOrRefreshing get() = isLoading || isRefreshing
    val isInitialLoading get() = (isLoading || isRefreshing) && items.isEmpty()

    fun itemsSnapshot(n: Int): ImmutableList<T> =
        items.take(n).toPersistentList()
}

fun UiPaginationState<*>.toPaginatedLazyColumnState(): PaginatedLazyColumnState =
    PaginatedLazyColumnState(
        isLoading = isLoadingOrRefreshing,
        isInitialLoading = isInitialLoading,
        canLoadNext = !endReached,
        isEmpty = items.isEmpty(),
        errorRes = error?.asRes(),
    )

fun <T, R> PaginationState<T>.toTrackItem(itemsMapper: (T) -> R): UiPaginationState<R> =
    UiPaginationState(
        items = items.map(transform = itemsMapper).toPersistentList(),
        error = error,
        isLoading = isLoading,
        isRefreshing = isRefreshing,
        endReached = endReached,
    )