package com.brbx.data.pagination

import com.brbx.domain.model.common.RequestResult
import com.brbx.domain.model.common.onError
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.pagination.PaginationState
import com.brbx.domain.pagination.Paginator
import com.brbx.network.model.base.ScPaginatedDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlin.concurrent.Volatile

internal fun <Dto, Domain> flowPaginator(
    mapper: (Dto) -> Domain,
    keySelector: ((Domain) -> Any?)? = null,
    call: suspend (key: String?) -> RequestResult<ScPaginatedDto<Dto>>,
): Paginator<Domain> =
    FlowPaginator(
        call = call,
        mapper = mapper,
        keySelector = keySelector,
    )

private class FlowPaginator<Dto, Domain>(
    private val call: suspend (key: String?) -> RequestResult<ScPaginatedDto<Dto>>,
    private val mapper: (Dto) -> Domain,
    private val keySelector: ((Domain) -> Any?)? = null,
) : Paginator<Domain> {

    private val loadMutex = Mutex()

    @Volatile
    private var key: String? = null
    private val _state = MutableStateFlow(value = PaginationState<Domain>())
    private val currentState get() = _state.value

    override val state = _state.asStateFlow()

    override suspend fun loadNext() {
        if (currentState.endReached) return
        load(isRefresh = false)
    }

    override suspend fun refresh() = load(isRefresh = true)

    override fun prepend(item: Domain) {
        val itemKey = keySelector?.invoke(item)
        mutate {
            val filtered = if (itemKey != null) {
                items.filterNot { keySelector.invoke(it) == itemKey }
            } else {
                items
            }
            copy(items = listOf(item) + filtered)
        }
    }

    private suspend fun load(isRefresh: Boolean) {
        if (currentState.isLoading || currentState.isRefreshing) return

        if (isRefresh) key = null

        if (!loadMutex.tryLock()) return

        mutate {
            copy(
                isRefreshing = isRefresh,
                isLoading = !isRefresh,
                endReached = !isRefresh && endReached,
                error = null,
            )
        }

        call(key) onSuccess { paged ->
            val mappedItems = paged.collection.map(transform = mapper)
            val currentItems = if (isRefresh) emptyList() else currentState.items

            val newItems = deduplicate(
                existingItems = currentItems,
                incomingItems = mappedItems,
            )

            val nextKey = paged.nextHref
            val isEndOfList = nextKey.isNullOrBlank() ||
                    nextKey == key ||
                    (!isRefresh && newItems.isEmpty())

            key = if (isEndOfList) null else nextKey

            mutate {
                copy(
                    isRefreshing = false,
                    isLoading = false,
                    items = if (isRefresh) newItems else items + newItems,
                    endReached = isEndOfList,
                )
            }
        } onError { e ->
            mutate {
                copy(
                    isRefreshing = false,
                    isLoading = false,
                    error = e,
                )
            }
        }

        loadMutex.unlock()
    }

    private fun deduplicate(
        existingItems: List<Domain>,
        incomingItems: List<Domain>,
    ): List<Domain> {
        val selector = keySelector ?: return incomingItems
        val existingKeys = existingItems.mapNotNullTo(mutableSetOf(), selector)
        val seen = mutableSetOf<Any>()

        return incomingItems.filter { item ->
            val itemKey = selector(item) ?: return@filter true
            existingKeys.add(itemKey) && seen.add(itemKey)
        }
    }

    private fun mutate(function: PaginationState<Domain>.() -> PaginationState<Domain>) =
        _state.update(function)
}
