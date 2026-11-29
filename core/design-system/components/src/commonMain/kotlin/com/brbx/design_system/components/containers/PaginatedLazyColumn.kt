package com.brbx.design_system.components.containers

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

private const val LoadingPlaceholderKey = "PaginatedLazyColumn_DefaultLoadingPlaceholderKey"

@Composable
fun PaginatedLazyColumn(
    isLoading: Boolean,
    onLoadNext: () -> Unit,
    modifier: Modifier = Modifier,
    isInitialLoading: Boolean = false,
    canLoadNext: Boolean = true,
    state: LazyListState = rememberLazyListState(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    contentPadding: PaddingValues = PaddingValues(all = mDimens.zero),
    loadBuffer: Int = 3,
    initialLoadingPlaceholder: @Composable BoxScope.() -> Unit = { DefaultInitialLoadingPlaceholder() },
    loadingPlaceholder: LazyListScope.() -> Unit = { defaultLoadingPlaceholder() },
    content: LazyListScope.() -> Unit,
) {
    val currentCanLoadNext by rememberUpdatedState(canLoadNext)
    val currentIsLoading by rememberUpdatedState(isLoading)
    val currentIsInitialLoading by rememberUpdatedState(isInitialLoading)
    val currentOnLoadNext by rememberUpdatedState(onLoadNext)

    LaunchedEffect(key1 = state) {
        snapshotFlow {
            val layoutInfo = state.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

            !currentIsInitialLoading &&
                currentCanLoadNext &&
                !currentIsLoading &&
                totalItems > 0 &&
                lastVisibleItem >= totalItems - loadBuffer - 1
        }
            .distinctUntilChanged()
            .filter { shouldLoad -> shouldLoad }
            .collect {
                currentOnLoadNext()
            }
    }

    Crossfade(
        targetState = isInitialLoading,
        animationSpec = mMotion.nonSpatialFastSpec(),
        modifier = modifier,
    ) { initialLoading ->
        if (initialLoading) {
            InitialLoadingContainer(
                modifier = Modifier.fillMaxSize(),
                content = initialLoadingPlaceholder,
            )
        } else {
            LazyColumn(
                state = state,
                verticalArrangement = verticalArrangement,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize(),
            ) {
                content()

                if (isLoading && canLoadNext && !isInitialLoading) {
                    loadingPlaceholder()
                }
            }
        }
    }
}

@Composable
private fun InitialLoadingContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
        content = content,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DefaultInitialLoadingPlaceholder() =
    ContainedLoadingIndicator()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun LazyListScope.defaultLoadingPlaceholder() =
    item(key = LoadingPlaceholderKey) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .animateItem(),
            contentAlignment = Alignment.Center,
        ) {
            ContainedLoadingIndicator(modifier = Modifier.padding(all = mDimens.micro4))
        }
    }

@Composable
@EchoFlowPreview
private fun PaginatedLazyColumnPreview() =
    PaginatedLazyColumn(
        isLoading = true,
        onLoadNext = {},
    ) {
        items(count = 3) { index ->
            Text(
                text = "Item ${index + 1}",
                modifier = Modifier.padding(all = mDimens.micro4),
            )
        }
    }

@Composable
@EchoFlowPreview
private fun PaginatedLazyColumnInitialLoadingPreview() =
    PaginatedLazyColumn(
        isLoading = true,
        isInitialLoading = true,
        onLoadNext = {},
        modifier = Modifier.fillMaxSize(),
    ) {}
