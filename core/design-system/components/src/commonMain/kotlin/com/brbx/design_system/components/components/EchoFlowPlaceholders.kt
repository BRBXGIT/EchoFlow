package com.brbx.design_system.components.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.utils.rememberWith
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mTypography
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.broken.Arrows
import dev.chiksmedina.solar.broken.EssentionalUi
import dev.chiksmedina.solar.broken.arrows.Refresh
import dev.chiksmedina.solar.broken.essentionalui.DangerCircle
import dev.chiksmedina.solar.broken.essentionalui.InfoCircle
import echoflow.core.design_system.components.generated.resources.DesignComponentsRes
import echoflow.core.design_system.components.generated.resources.paginated_list_empty_description
import echoflow.core.design_system.components.generated.resources.paginated_list_empty_title
import echoflow.core.design_system.components.generated.resources.paginated_list_error_description
import echoflow.core.design_system.components.generated.resources.paginated_list_error_title
import echoflow.core.design_system.components.generated.resources.paginated_list_retry_button_label
import org.jetbrains.compose.resources.stringResource

private val IconBadgeSize = 56.dp

@Immutable
data class PlaceholderAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

// =========================================================================
// GENERIC PLACEHOLDER (Slot API: Container + Content)
// =========================================================================

@Composable
fun EchoFlowPlaceholder(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    iconTint: Color = mColors.primary,
    iconContainerColor: Color = mColors.primaryContainer,
    action: PlaceholderAction? = null,
    contentPadding: PaddingValues = PaddingValues(
        start = mDimens.macro4,
        end = mDimens.macro4,
        bottom = mDimens.macro8,
    ),
) =
    EchoFlowPlaceholderContainer(
        contentPadding = contentPadding,
        modifier = modifier,
    ) {
        EchoFlowPlaceholderContent(
            icon = icon,
            title = title,
            description = description,
            iconTint = iconTint,
            iconContainerColor = iconContainerColor,
            action = action,
        )
    }

@Composable
private fun EchoFlowPlaceholderContainer(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Box(
        modifier = modifier.padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = mDimens.micro4),
            content = content,
        )
    }

@Composable
private fun EchoFlowPlaceholderContent(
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
            .size(size = IconBadgeSize)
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
// COMMON STATE PLACEHOLDERS
// =========================================================================

@Composable
fun EchoFlowLoadingPlaceholder(modifier: Modifier = Modifier) =
    EchoFlowLoadingPlaceholderContainer(modifier) {
        EchoFlowLoadingPlaceholderContent()
    }

@Composable
private fun EchoFlowLoadingPlaceholderContainer(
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
private fun EchoFlowLoadingPlaceholderContent() =
    ContainedLoadingIndicator()

@Composable
fun EchoFlowEmptyPlaceholder(
    modifier: Modifier = Modifier,
    icon: ImageVector = BrokenSolar.EssentionalUi.InfoCircle,
    title: String = stringResource(DesignComponentsRes.string.paginated_list_empty_title),
    description: String = stringResource(DesignComponentsRes.string.paginated_list_empty_description),
) =
    EchoFlowPlaceholder(
        icon = icon,
        title = title,
        description = description,
        modifier = modifier,
        iconTint = mColors.primary,
        iconContainerColor = mColors.primaryContainer,
    )

@Composable
fun EchoFlowErrorPlaceholder(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(DesignComponentsRes.string.paginated_list_error_title),
    description: String = stringResource(DesignComponentsRes.string.paginated_list_error_description),
    retryLabel: String = stringResource(DesignComponentsRes.string.paginated_list_retry_button_label),
) =
    EchoFlowPlaceholder(
        icon = BrokenSolar.EssentionalUi.DangerCircle,
        title = title,
        description = description,
        modifier = modifier,
        iconTint = mColors.error,
        iconContainerColor = mColors.errorContainer,
        action = PlaceholderAction(
            icon = BrokenSolar.Arrows.Refresh,
            label = retryLabel,
            onClick = onRetry,
        ),
    )

// =========================================================================
// PREVIEWS
// =========================================================================

@Composable
@EchoFlowPreview
private fun EchoFlowLoadingPlaceholderPreview() =
    EchoFlowLoadingPlaceholder(modifier = Modifier.fillMaxSize())

@Composable
@EchoFlowPreview
private fun EchoFlowEmptyPlaceholderPreview() =
    EchoFlowEmptyPlaceholder(modifier = Modifier.fillMaxSize())

@Composable
@EchoFlowPreview
private fun EchoFlowErrorPlaceholderPreview() =
    EchoFlowErrorPlaceholder(
        onRetry = {},
        modifier = Modifier.fillMaxSize(),
    )
