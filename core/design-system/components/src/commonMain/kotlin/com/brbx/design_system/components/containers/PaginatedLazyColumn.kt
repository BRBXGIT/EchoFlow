package com.brbx.design_system.components.containers

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.brbx.debug.compose.EchoFlowScreenPreview
import com.brbx.design_system.components.components.ButtonWithIcon
import com.brbx.design_system.components.components.EchoFlowEmptyPlaceholder
import com.brbx.design_system.components.components.EchoFlowErrorPlaceholder
import com.brbx.design_system.components.components.EchoFlowIcon
import com.brbx.design_system.components.components.EchoFlowLoadingPlaceholder
import com.brbx.design_system.components.utils.rememberDerivedStateOf
import com.brbx.design_system.components.utils.rememberWith
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes
import com.brbx.design_system.theme.mTypography
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.broken.Arrows
import dev.chiksmedina.solar.broken.EssentionalUi
import dev.chiksmedina.solar.broken.arrows.Refresh
import dev.chiksmedina.solar.broken.essentionalui.DangerCircle
import echoflow.core.design_system.components.generated.resources.DesignComponentsRes
import echoflow.core.design_system.components.generated.resources.paginated_list_error_description
import echoflow.core.design_system.components.generated.resources.paginated_list_error_title
import echoflow.core.design_system.components.generated.resources.paginated_list_retry_button_label
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val LoadBuffer = 3

private const val LoadingPlaceholderKey = "PaginatedLazyColumn_DefaultLoadingPlaceholderKey"
private const val LoadingPlaceholderType = "PaginatedLazyColumn_DefaultLoadingPlaceholderType"

private const val ErrorItemKey = "PaginatedLazyColumn_ErrorItemKey"
private const val ErrorItemType = "PaginatedLazyColumn_ErrorItemType"

enum class PaginatedContentState {
    InitialLoading,
    Empty,
    Error,
    Content,
}

@Immutable
data class PaginatedLazyColumnState(
    val isLoading: Boolean = false,
    val isInitialLoading: Boolean = false,
    val canLoadNext: Boolean = true,
    val isEmpty: Boolean = false,
    val errorRes: StringResource? = null,
) {
    internal val hasInitialError: Boolean get() = isEmpty && errorRes != null && !isInitialLoading && !isLoading
    internal val hasPaginationError: Boolean get() = !isEmpty && errorRes != null && !isInitialLoading && !isLoading
}

fun PaginatedLazyColumnState.toContentState(): PaginatedContentState =
    when {
        isInitialLoading -> PaginatedContentState.InitialLoading
        hasInitialError -> PaginatedContentState.Error
        isEmpty -> PaginatedContentState.Empty
        else -> PaginatedContentState.Content
    }

@Immutable
private data class FooterState(
    val showLoading: Boolean,
    val showError: Boolean,
)

// =========================================================================
// ENTRY POINT
// =========================================================================

@Composable
fun PaginatedLazyColumn(
    stateProvider: () -> PaginatedLazyColumnState,
    onLoadNext: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    contentPadding: PaddingValues = PaddingValues(all = mDimens.zero),
    initialLoadingContent: @Composable () -> Unit = { EchoFlowLoadingPlaceholder(Modifier.fillMaxSize()) },
    emptyContent: @Composable () -> Unit = { EchoFlowEmptyPlaceholder(Modifier.fillMaxSize()) },
    errorContent: @Composable () -> Unit = {
        val error = stateProvider().errorRes
        EchoFlowErrorPlaceholder(
            onRetry = onRetry,
            description = error?.let { stringResource(it) }
                ?: stringResource(DesignComponentsRes.string.paginated_list_error_description),
            modifier = Modifier.fillMaxSize(),
        )
    },
    content: LazyListScope.() -> Unit,
) {
    PaginationScrollEffect(
        listState = listState,
        stateProvider = stateProvider,
        onLoadNext = onLoadNext,
    )

    PaginatedLazyColumnContainer(
        stateProvider = stateProvider,
        modifier = modifier,
    ) { contentState ->
        PaginatedLazyColumnContent(
            contentState = contentState,
            stateProvider = stateProvider,
            listState = listState,
            verticalArrangement = verticalArrangement,
            contentPadding = contentPadding,
            onRetry = onRetry,
            initialLoadingContent = initialLoadingContent,
            emptyContent = emptyContent,
            errorContent = errorContent,
            content = content,
        )
    }
}

// =========================================================================
// EFFECTS
// =========================================================================

@Composable
private fun PaginationScrollEffect(
    listState: LazyListState,
    stateProvider: () -> PaginatedLazyColumnState,
    onLoadNext: () -> Unit,
) {
    val currentStateProvider = rememberUpdatedState(stateProvider)
    val currentOnLoadNext = rememberUpdatedState(onLoadNext)
    LaunchedEffect(key1 = listState) {
        snapshotFlow {
            val state = currentStateProvider.value()
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

            !state.isInitialLoading &&
                    state.canLoadNext &&
                    !state.isLoading &&
                    state.errorRes == null &&
                    totalItems > 0 &&
                    lastVisibleItem >= totalItems - LoadBuffer - 1
        }
            .distinctUntilChanged()
            .filter { shouldLoad -> shouldLoad }
            .collect {
                currentOnLoadNext.value()
            }
    }
}

// =========================================================================
// ROOT CONTAINERS & CONTENT ROUTER
// =========================================================================

@Composable
private fun PaginatedLazyColumnContainer(
    stateProvider: () -> PaginatedLazyColumnState,
    modifier: Modifier = Modifier,
    content: @Composable (PaginatedContentState) -> Unit,
) {
    val contentState by rememberDerivedStateOf(stateProvider) { stateProvider().toContentState() }
    Crossfade(
        targetState = contentState,
        animationSpec = mMotion.nonSpatialFastSpec(),
        modifier = modifier,
        content = content,
    )
}

@Composable
private fun PaginatedLazyColumnContent(
    contentState: PaginatedContentState,
    stateProvider: () -> PaginatedLazyColumnState,
    listState: LazyListState,
    verticalArrangement: Arrangement.Vertical,
    contentPadding: PaddingValues,
    onRetry: () -> Unit,
    initialLoadingContent: @Composable () -> Unit,
    emptyContent: @Composable () -> Unit,
    errorContent: @Composable () -> Unit,
    content: LazyListScope.() -> Unit,
) =
    when (contentState) {
        PaginatedContentState.InitialLoading -> {
            initialLoadingContent()
        }
        PaginatedContentState.Empty -> {
            emptyContent()
        }
        PaginatedContentState.Error -> {
            errorContent()
        }
        PaginatedContentState.Content -> {
            PaginatedListContent(
                stateProvider = stateProvider,
                listState = listState,
                verticalArrangement = verticalArrangement,
                contentPadding = contentPadding,
                onRetry = onRetry,
                modifier = Modifier.fillMaxSize(),
                content = content,
            )
        }
    }

// =========================================================================
// MAIN LIST CONTENT
// =========================================================================

@Composable
private fun PaginatedListContent(
    stateProvider: () -> PaginatedLazyColumnState,
    listState: LazyListState,
    verticalArrangement: Arrangement.Vertical,
    contentPadding: PaddingValues,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    val footerState by rememberDerivedStateOf(stateProvider) {
        val state = stateProvider()
        FooterState(
            showLoading = state.isLoading && state.canLoadNext,
            showError = state.hasPaginationError,
        )
    }

    LazyColumn(
        state = listState,
        verticalArrangement = verticalArrangement,
        contentPadding = contentPadding,
        modifier = modifier,
    ) {
        content()

        when {
            footerState.showLoading -> defaultLoadingPlaceholder()
            footerState.showError -> paginationErrorItem(
                errorProvider = { stateProvider().errorRes },
                onRetry = onRetry,
            )
        }
    }
}

// =========================================================================
// PAGINATION LOADING PLACEHOLDER
// =========================================================================

private fun LazyListScope.defaultLoadingPlaceholder() =
    item(
        key = LoadingPlaceholderKey,
        contentType = LoadingPlaceholderType,
    ) {
        EchoFlowLoadingPlaceholder(
            modifier = Modifier
                .fillMaxWidth()
                .animateItem(),
        )
    }

// =========================================================================
// PAGINATION ERROR ITEM
// =========================================================================

private fun LazyListScope.paginationErrorItem(
    errorProvider: () -> StringResource?,
    onRetry: () -> Unit,
) =
    item(
        key = ErrorItemKey,
        contentType = ErrorItemType,
    ) {
        PaginationErrorItemContainer(modifier = Modifier.animateItem()) {
            PaginationErrorItemContent(
                errorProvider = errorProvider,
                onRetry = onRetry,
            )
        }
    }

@Composable
private fun PaginationErrorItemContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = mShapes.extraLarge,
        color = mColors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = mDimens.micro7,
                    vertical = mDimens.micro6,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(mDimens.micro4),
            content = content,
        )
    }

@Composable
private fun PaginationErrorItemContent(
    errorProvider: () -> StringResource?,
    onRetry: () -> Unit,
) {
    PaginationErrorHeader(errorProvider)
    ReloadButton(onClick = onRetry)
}

@Composable
private fun PaginationErrorHeader(errorProvider: () -> StringResource?) {
    val error = errorProvider()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro3),
    ) {
        EchoFlowIcon(
            imageVector = BrokenSolar.EssentionalUi.DangerCircle,
            tint = mColors.error,
            modifier = Modifier.size(mDimens.macro2),
        )
        Text(
            text = error?.let { stringResource(it) } ?: stringResource(DesignComponentsRes.string.paginated_list_error_title),
            style = mTypography.bodyMedium.rememberWith {
                copy(fontWeight = FontWeight.Medium)
            },
            color = mColors.onSurface,
        )
    }
}

// =========================================================================
// SHARED COMPONENTS
// =========================================================================

@Composable
private fun ReloadButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    ButtonWithIcon(
        onClick = onClick,
        icon = BrokenSolar.Arrows.Refresh,
        text = stringResource(DesignComponentsRes.string.paginated_list_retry_button_label),
        iconSize = mDimens.macro1,
        modifier = modifier,
    )

// =========================================================================
// PREVIEWS
// =========================================================================

@Composable
@EchoFlowScreenPreview
private fun PaginatedLazyColumnPreview() =
    PaginatedLazyColumn(
        stateProvider = { PaginatedLazyColumnState(isLoading = true) },
        onLoadNext = {},
        onRetry = {},
        modifier = Modifier.fillMaxSize(),
    ) {
        items(count = 3) { index ->
            Text(
                text = "Item ${index + 1}",
                color = mColors.onBackground,
                modifier = Modifier.padding(all = mDimens.micro4),
            )
        }
    }

@Composable
@EchoFlowScreenPreview
private fun PaginatedLazyColumnEmptyPreview() =
    PaginatedLazyColumn(
        stateProvider = {
            PaginatedLazyColumnState(
                isEmpty = true,
                isInitialLoading = false,
                isLoading = false,
            )
        },
        onLoadNext = {},
        onRetry = {},
        modifier = Modifier.fillMaxSize(),
    ) {}

@Composable
@EchoFlowScreenPreview
private fun PaginatedLazyColumnInitialLoadingPreview() =
    PaginatedLazyColumn(
        stateProvider = {
            PaginatedLazyColumnState(
                isLoading = true,
                isInitialLoading = true,
                isEmpty = true,
            )
        },
        onLoadNext = {},
        onRetry = {},
        modifier = Modifier.fillMaxSize(),
    ) {}

@Composable
@EchoFlowScreenPreview
private fun PaginatedLazyColumnInitialErrorPreview() =
    PaginatedLazyColumn(
        stateProvider = {
            PaginatedLazyColumnState(
                isEmpty = true,
                errorRes = DesignComponentsRes.string.paginated_list_error_description,
            )
        },
        onLoadNext = {},
        onRetry = {},
        modifier = Modifier.fillMaxSize(),
    ) {}

@Composable
@EchoFlowScreenPreview
private fun PaginatedLazyColumnPaginationErrorPreview() =
    PaginatedLazyColumn(
        stateProvider = {
            PaginatedLazyColumnState(
                errorRes = DesignComponentsRes.string.paginated_list_error_title,
            )
        },
        onLoadNext = {},
        onRetry = {},
        contentPadding = PaddingValues(all = mDimens.micro8),
        verticalArrangement = Arrangement.spacedBy(mDimens.micro5),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(count = 3) { index ->
            Text(
                text = "Item ${index + 1}",
                color = mColors.onBackground,
                modifier = Modifier.padding(all = mDimens.micro4),
            )
        }
    }