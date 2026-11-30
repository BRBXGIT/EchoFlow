package com.brbx.design_system.components.containers

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.brbx.debug.compose.EchoFlowScreenPreview
import com.brbx.design_system.components.components.ButtonWithIcon
import com.brbx.design_system.components.components.EchoFlowIcon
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
import dev.chiksmedina.solar.broken.essentionalui.InfoCircle
import echoflow.core.design_system.components.generated.resources.DesignComponentsRes
import echoflow.core.design_system.components.generated.resources.paginated_lazy_column_empty_description
import echoflow.core.design_system.components.generated.resources.paginated_lazy_column_empty_title
import echoflow.core.design_system.components.generated.resources.paginated_lazy_column_error_description
import echoflow.core.design_system.components.generated.resources.paginated_lazy_column_error_title
import echoflow.core.design_system.components.generated.resources.paginated_lazy_column_reload_label
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val LoadBuffer = 3

private const val LoadingPlaceholderKey = "PaginatedLazyColumn_DefaultLoadingPlaceholderKey"
private const val LoadingPlaceholderType = "PaginatedLazyColumn_DefaultLoadingPlaceholderType"

private const val ErrorItemKey = "PaginatedLazyColumn_ErrorItemKey"
private const val ErrorItemType = "PaginatedLazyColumn_ErrorItemType"

private enum class PaginatedContentState {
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

private fun PaginatedLazyColumnState.toContentState(): PaginatedContentState =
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

@Immutable
data class PlaceholderAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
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
    initialLoadingContent: @Composable () -> Unit = { PaginatedLCInitialLoading(Modifier.fillMaxSize()) },
    emptyContent: @Composable () -> Unit = { PaginatedLCEmptyState(Modifier.fillMaxSize()) },
    errorContent: @Composable () -> Unit = {
        PaginatedLCInitialErrorState(
            onRetry = onRetry,
            modifier = Modifier.fillMaxSize(),
            errorProvider = { stateProvider().errorRes }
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
    val currentOnLoadNext = rememberUpdatedState(onLoadNext)
    LaunchedEffect(key1 = listState) {
        snapshotFlow {
            val state = stateProvider()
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
// PUBLIC SHARED PLACEHOLDERS
// =========================================================================

@Composable
fun PaginatedPlaceholder(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    iconTint: Color = mColors.primary,
    iconContainerColor: Color = mColors.primaryContainer,
    action: PlaceholderAction? = null,
) =
    PaginatedPlaceholderContainer(modifier) {
        PaginatedPlaceholderContent(
            icon = icon,
            title = title,
            description = description,
            iconTint = iconTint,
            iconContainerColor = iconContainerColor,
            action = action,
        )
    }

@Composable
private fun PaginatedPlaceholderContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Box(
        modifier = modifier.padding(
            start = mDimens.macro4,
            end = mDimens.macro4,
            bottom = mDimens.macro8,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = mDimens.micro4),
            content = content,
        )
    }

@Composable
private fun PaginatedPlaceholderContent(
    icon: ImageVector,
    title: String,
    description: String,
    iconTint: Color,
    iconContainerColor: Color,
    action: PlaceholderAction?,
) {
    PlaceholderIconBadge(
        icon = icon,
        tint = iconTint,
        containerColor = iconContainerColor,
    )
    PlaceholderTitle(title = title)
    PlaceholderDescription(description = description)

    if (action != null) {
        ButtonWithIcon(
            onClick = action.onClick,
            icon = action.icon,
            text = action.label,
            iconSize = mDimens.macro1,
            modifier = Modifier.padding(top = mDimens.micro2),
        )
    }
}

@Composable
private fun PlaceholderIconBadge(
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
) =
    Box(
        modifier = Modifier
            .size(size = 56.dp)
            .background(
                color = containerColor,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        EchoFlowIcon(
            imageVector = icon,
            tint = tint,
            modifier = Modifier.size(size = mDimens.macro3),
        )
    }

@Composable
private fun PlaceholderTitle(title: String) =
    Text(
        text = title,
        style = mTypography.titleMedium.rememberWith {
            copy(fontWeight = FontWeight.SemiBold)
        },
        color = mColors.onSurface,
        textAlign = TextAlign.Center,
    )

@Composable
private fun PlaceholderDescription(description: String) =
    Text(
        text = description,
        style = mTypography.bodyMedium,
        color = mColors.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )

// =========================================================================
// DEFAULT PLACEHOLDER IMPLEMENTATIONS
// =========================================================================

@Composable
fun PaginatedLCInitialLoading(modifier: Modifier = Modifier) =
    PaginatedInitialLoadingContainer(modifier) {
        PaginatedInitialLoadingContent()
    }

@Composable
private fun PaginatedInitialLoadingContainer(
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
private fun PaginatedInitialLoadingContent() =
    ContainedLoadingIndicator()

@Composable
fun PaginatedLCEmptyState(
    modifier: Modifier = Modifier,
    icon: ImageVector = BrokenSolar.EssentionalUi.InfoCircle,
    title: String = stringResource(DesignComponentsRes.string.paginated_lazy_column_empty_title),
    description: String = stringResource(DesignComponentsRes.string.paginated_lazy_column_empty_description),
) =
    PaginatedPlaceholder(
        icon = icon,
        title = title,
        description = description,
        modifier = modifier,
        iconTint = mColors.primary,
        iconContainerColor = mColors.primaryContainer,
    )

@Composable
fun PaginatedLCInitialErrorState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    action: PlaceholderAction = PlaceholderAction(
        icon = BrokenSolar.Arrows.Refresh,
        label = stringResource(DesignComponentsRes.string.paginated_lazy_column_reload_label),
        onClick = onRetry
    ),
    errorProvider: () -> StringResource? = { null },
) {
    val error = errorProvider()
    PaginatedPlaceholder(
        icon = BrokenSolar.EssentionalUi.DangerCircle,
        title = stringResource(DesignComponentsRes.string.paginated_lazy_column_error_title),
        description = error?.let { stringResource(it) } ?: stringResource(DesignComponentsRes.string.paginated_lazy_column_error_description),
        modifier = modifier,
        iconTint = mColors.error,
        iconContainerColor = mColors.errorContainer,
        action = action,
    )
}

// =========================================================================
// PAGINATION LOADING PLACEHOLDER
// =========================================================================

private fun LazyListScope.defaultLoadingPlaceholder() =
    item(
        key = LoadingPlaceholderKey,
        contentType = LoadingPlaceholderType,
    ) {
        LoadingPlaceholderContainer(modifier = Modifier.animateItem()) {
            LoadingPlaceholderContent()
        }
    }

@Composable
private fun LoadingPlaceholderContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
        content = content,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoadingPlaceholderContent() =
    ContainedLoadingIndicator(modifier = Modifier.padding(all = mDimens.micro4))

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
            text = error?.let { stringResource(it) } ?: stringResource(DesignComponentsRes.string.paginated_lazy_column_error_title),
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
        text = stringResource(DesignComponentsRes.string.paginated_lazy_column_reload_label),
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
                errorRes = DesignComponentsRes.string.paginated_lazy_column_error_description,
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
                errorRes = DesignComponentsRes.string.paginated_lazy_column_error_title,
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