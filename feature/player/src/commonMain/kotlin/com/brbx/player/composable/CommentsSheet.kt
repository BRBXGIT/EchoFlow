package com.brbx.player.composable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import com.brbx.design_system.components.components.EchoFlowIcon
import com.brbx.design_system.components.components.EchoFlowRemoteImage
import com.brbx.design_system.components.components.EchoFlowSheet
import com.brbx.design_system.components.components.EllipsedText
import com.brbx.design_system.components.containers.PaginatedLazyColumn
import com.brbx.design_system.components.utils.rememberColorProducer
import com.brbx.design_system.components.utils.rememberDerivedStateOf
import com.brbx.design_system.theme.gFlexFontFamily
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes
import com.brbx.design_system.theme.mTypography
import com.brbx.feature_common.model.UiPaginationState
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiComment
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.broken.ArrowsAction
import dev.chiksmedina.solar.broken.EssentionalUi
import dev.chiksmedina.solar.broken.arrowsaction.ArrowToTopLeft
import dev.chiksmedina.solar.broken.essentionalui.DangerCircle
import echoflow.feature.player.generated.resources.Res
import echoflow.feature.player.generated.resources.post_comment_exception_label
import echoflow.feature.player.generated.resources.write_comment_label
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

// =========================================================================
// COLORS CONFIGURATION
// =========================================================================

private val CommentItemColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.surface,
        content = mColors.onSurface,
    )

private val ErrorLabelColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.errorContainer,
        content = mColors.error,
    )

private val CommentInputColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.surfaceContainerHighest,
        content = mColors.onSurface,
    )

private val SendButtonColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.primary,
        content = mColors.onPrimary,
    )

// =========================================================================
// ROOT SHEET CONTAINER
// =========================================================================

@Composable
fun CommentsSheet(
    isVisibleProvider: () -> Boolean,
    paginationStateProvider: () -> UiPaginationState<UiComment>,
    hasPostExceptionProvider: () -> Boolean,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentsSheetContainer(
        isVisibleProvider = isVisibleProvider,
        dispatchIntent = dispatchIntent,
        modifier = modifier,
    ) { scrollBehavior ->
        CommentsSheetAdaptiveContainer(
            modifier = Modifier
                .fillMaxWidth()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
        ) {
            CommentsSheetContent(
                paginationStateProvider = paginationStateProvider,
                hasPostExceptionProvider = hasPostExceptionProvider,
                dispatchIntent = dispatchIntent,
                onTimestampClick = { /* TODO */ },
            )
        }
    }

@Composable
private fun CommentsSheetContainer(
    isVisibleProvider: () -> Boolean,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (TopAppBarScrollBehavior) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    EchoFlowSheet(
        isVisible = isVisibleProvider,
        scrollBehavior = scrollBehavior,
        onDismissRequest = { dispatchIntent(PlayerIntent.Comments.ToggleSheetVisibility) },
        modifier = modifier,
    ) {
        content(scrollBehavior)
    }
}

@Composable
private fun CommentsSheetAdaptiveContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        modifier = modifier
            .fillMaxHeight(0.82f)
            .imePadding(),
        content = content,
    )

// =========================================================================
// SHEET CONTENT & STATE DELEGATION
// =========================================================================

@Composable
private fun BoxScope.CommentsSheetContent(
    paginationStateProvider: () -> UiPaginationState<UiComment>,
    hasPostExceptionProvider: () -> Boolean,
    dispatchIntent: (PlayerIntent) -> Unit,
    onTimestampClick: (String) -> Unit,
) {
    val isInputVisible = remember { mutableStateOf(true) }

    val scrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (delta < -10f) {
                    isInputVisible.value = false
                } else if (delta > 10f) {
                    isInputVisible.value = true
                }
                return Offset.Zero
            }
        }
    }

    val isInitialLoading by rememberDerivedStateOf(paginationStateProvider) {
        paginationStateProvider().isInitialLoading
    }

    CrossfadeStateContainer(
        isInitialLoadingProvider = { isInitialLoading },
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollConnection),
    ) { isInitial ->
        if (isInitial) {
            CommentsLoadingIndicator(Modifier.fillMaxSize())
        } else {
            CommentsListSection(
                paginationStateProvider = paginationStateProvider,
                onLoadNext = { dispatchIntent(PlayerIntent.Comments.LoadNext) },
                onTimestampClick = onTimestampClick,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    FloatingInputOverlay(
        isVisibleProvider = { isInputVisible.value },
        hasErrorProvider = hasPostExceptionProvider,
        onSendComment = { dispatchIntent(PlayerIntent.Comments.PostComment(it)) },
        modifier = Modifier.align(Alignment.BottomCenter)
    )
}

@Composable
private fun CrossfadeStateContainer(
    isInitialLoadingProvider: () -> Boolean,
    modifier: Modifier = Modifier,
    content: @Composable (Boolean) -> Unit,
) {
    Crossfade(
        targetState = isInitialLoadingProvider(),
        animationSpec = mMotion.nonSpatialFastSpec(),
        modifier = modifier,
    ) { isInitialLoading ->
        content(isInitialLoading)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CommentsLoadingIndicator(modifier: Modifier = Modifier) =
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        ContainedLoadingIndicator()
    }

// =========================================================================
// COMMENTS LIST SECTION
// =========================================================================

@Composable
private fun CommentsListSection(
    paginationStateProvider: () -> UiPaginationState<UiComment>,
    onLoadNext: () -> Unit,
    onTimestampClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val paginationState by rememberDerivedStateOf(paginationStateProvider) { paginationStateProvider() }

    PaginatedLazyColumn(
        isLoading = paginationState.isLoadingOrRefreshing,
        canLoadNext = !paginationState.endReached,
        onLoadNext = onLoadNext,
        contentPadding = PaddingValues(mDimens.micro8),
        verticalArrangement = Arrangement.spacedBy(mDimens.micro5),
        modifier = modifier,
    ) {
        items(
            items = paginationState.items,
            key = { it.id }
        ) { comment ->
            ExpressiveCommentItem(
                commentProvider = { comment },
                onTimestampClick = { onTimestampClick(comment.timestamp) }
            )
        }
    }
}

// =========================================================================
// EXPRESSIVE COMMENT ITEM & REPLIES
// =========================================================================

@Composable
private fun ExpressiveCommentItem(
    commentProvider: () -> UiComment,
    onTimestampClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasReplies by rememberDerivedStateOf(commentProvider) { commentProvider().replies.isNotEmpty() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(mDimens.micro4)
    ) {
        ExpressiveCommentItemContainer {
            ExpressiveCommentItemContent(
                commentProvider = commentProvider,
                onTimestampClick = onTimestampClick,
            )
        }

        if (hasReplies) {
            CommentRepliesSection(
                repliesProvider = { commentProvider().replies },
                onTimestampClick = onTimestampClick
            )
        }
    }
}

@Composable
private fun CommentRepliesSection(
    repliesProvider: () -> ImmutableList<UiComment>,
    onTimestampClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val replies by rememberDerivedStateOf(repliesProvider) { repliesProvider() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = mDimens.macro4),
        verticalArrangement = Arrangement.spacedBy(mDimens.micro4)
    ) {
        replies.forEach { reply ->
            ExpressiveCommentItemContainer {
                ExpressiveCommentItemContent(
                    commentProvider = { reply },
                    onTimestampClick = onTimestampClick
                )
            }
        }
    }
}

@Composable
private fun ExpressiveCommentItemContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = CommentItemColors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = mShapes.extraLarge,
        color = colors.container,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = mDimens.micro7,
                    vertical = mDimens.micro6,
                ),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(mDimens.micro6),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.content) {
                content()
            }
        }
    }
}

@Composable
private fun RowScope.ExpressiveCommentItemContent(
    commentProvider: () -> UiComment,
    onTimestampClick: () -> Unit,
) {
    CommentAvatar(
        avatarUrlProvider = { commentProvider().user.avatarUrl }
    )

    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(mDimens.micro1)
    ) {
        CommentHeaderRow(
            commentProvider = commentProvider,
            onTimestampClick = onTimestampClick
        )
        CommentBodyText(commentProvider = commentProvider)
    }
}

// =========================================================================
// COMMENT ITEM COMPONENTS
// =========================================================================

@Composable
private fun CommentAvatar(
    avatarUrlProvider: () -> String?,
    modifier: Modifier = Modifier,
) =
    EchoFlowRemoteImage(
        model = avatarUrlProvider(),
        modifier = modifier
            .size(mDimens.macro6)
            .clip(CircleShape)
            .background(mColors.primaryContainer)
    )

@Composable
private fun CommentHeaderRow(
    commentProvider: () -> UiComment,
    onTimestampClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentHeaderRowContainer(modifier) {
        CommentHeaderRowContent(
            commentProvider = commentProvider,
            onTimestampClick = onTimestampClick
        )
    }

@Composable
private fun CommentHeaderRowContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        content = content
    )

@Composable
private fun RowScope.CommentHeaderRowContent(
    commentProvider: () -> UiComment,
    onTimestampClick: () -> Unit,
) {
    CommentAuthorText(
        nameProvider = { commentProvider().user.name },
        modifier = Modifier.weight(1f, fill = false)
    )
    Spacer(modifier = Modifier.width(mDimens.micro8))
    CommentTimestampText(
        timestampProvider = { commentProvider().timestamp },
        onClick = onTimestampClick
    )
}

@Composable
private fun CommentAuthorText(
    nameProvider: () -> String,
    modifier: Modifier = Modifier,
) {
    val color = mColors.primary
    val fontFamily = gFlexFontFamily()

    EllipsedText(
        text = nameProvider(),
        color = ColorProducer { color },
        style = mTypography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
        ),
        modifier = modifier,
    )
}

@Composable
private fun CommentTimestampText(
    timestampProvider: () -> String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentTimestampTextContainer(onClick, modifier) {
        CommentTimestampTextContent(timestampProvider)
    }

@Composable
private fun CommentTimestampTextContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(
                horizontal = mDimens.micro3,
                vertical = mDimens.micro1,
            ),
        content = content
    )

@Composable
private fun CommentTimestampTextContent(
    timestampProvider: () -> String,
) {
    val color = mColors.onSurfaceVariant
    val fontFamily = gFlexFontFamily()

    EllipsedText(
        text = timestampProvider(),
        color = ColorProducer { color },
        style = mTypography.labelSmall.copy(
            fontFamily = fontFamily,
        ),
    )
}

@Composable
private fun CommentBodyText(
    commentProvider: () -> UiComment,
    modifier: Modifier = Modifier,
) {
    val body by rememberDerivedStateOf(commentProvider) { commentProvider().body }
    val contentColor = LocalContentColor.current
    val colorProducer = rememberColorProducer(contentColor)
    val fontFamily = gFlexFontFamily()

    Text(
        text = body,
        color = colorProducer(),
        style = mTypography.bodyMedium.copy(fontFamily = fontFamily),
        modifier = modifier
    )
}

// =========================================================================
// FLOATING INPUT OVERLAY & ERRORS
// =========================================================================

@Composable
private fun FloatingInputOverlay(
    isVisibleProvider: () -> Boolean,
    hasErrorProvider: () -> Boolean,
    onSendComment: (String) -> Unit,
    modifier: Modifier = Modifier,
) =
    FloatingInputOverlayContainer(
        isVisibleProvider = isVisibleProvider,
        modifier = modifier,
    ) {
        FloatingInputOverlayContent(
            hasErrorProvider = hasErrorProvider,
            onSendComment = onSendComment,
        )
    }

@Composable
private fun FloatingInputOverlayContainer(
    isVisibleProvider: () -> Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = isVisibleProvider(),
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = mMotion.fastSpatialSpec()
        ) + fadeIn(
            animationSpec = mMotion.nonSpatialFastSpec()
        ),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = mMotion.fastSpatialSpec()
        ) + fadeOut(
            animationSpec = mMotion.nonSpatialExtraFastSpec()
        ),
        modifier = modifier.fillMaxWidth(),
        content = content
    )
}

@Composable
private fun FloatingInputOverlayContent(
    hasErrorProvider: () -> Boolean,
    onSendComment: (String) -> Unit,
) =
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(mDimens.micro2),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(
                horizontal = mDimens.macro4,
                vertical = mDimens.micro6,
            )
    ) {
        CommentInputErrorLabel(hasErrorProvider)
        GeminiStyleCommentInput(onSendComment)
    }

@Composable
private fun CommentInputErrorLabel(
    isVisibleProvider: () -> Boolean,
    modifier: Modifier = Modifier,
) =
    CommentInputErrorLabelContainer(
        isVisibleProvider = isVisibleProvider,
        modifier = modifier,
    ) {
        CommentInputErrorLabelContent()
    }

@Composable
private fun CommentInputErrorLabelContainer(
    isVisibleProvider: () -> Boolean,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val isVisible = isVisibleProvider()
    val colors = ErrorLabelColors

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = mMotion.nonSpatialFastSpec()) +
                slideInVertically(animationSpec = mMotion.fastSpatialSpec()) { it / 2 },
        exit = fadeOut(animationSpec = mMotion.nonSpatialExtraFastSpec()) +
                slideOutVertically(animationSpec = mMotion.fastSpatialSpec()) { it / 2 },
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(mDimens.micro2),
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.container)
                .padding(
                    horizontal = mDimens.macro1,
                    vertical = mDimens.micro2,
                )
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.content) {
                content()
            }
        }
    }
}

@Composable
private fun CommentInputErrorLabelContent() {
    EchoFlowIcon(
        imageVector = BrokenSolar.EssentionalUi.DangerCircle,
        tint = LocalContentColor.current,
        modifier = Modifier.size(mDimens.macro1),
    )

    Text(
        text = stringResource(Res.string.post_comment_exception_label),
        color = LocalContentColor.current,
        style = mTypography.labelMedium.copy(
            fontWeight = FontWeight.Medium,
            fontFamily = gFlexFontFamily(),
        ),
    )
}

// =========================================================================
// GEMINI-STYLE COMMENT INPUT
// =========================================================================

@Composable
private fun GeminiStyleCommentInput(
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val inputText = remember { mutableStateOf("") }
    val isSendVisible = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        snapshotFlow { inputText.value }.collectLatest { text ->
            if (text.isBlank()) {
                isSendVisible.value = false
            } else {
                isSendVisible.value = false
                delay(1000L.milliseconds)
                isSendVisible.value = true
            }
        }
    }

    GeminiStyleCommentInputContainer(modifier) {
        GeminiStyleCommentInputContent(
            valueProvider = { inputText.value },
            isSendVisibleProvider = { isSendVisible.value },
            onValueChange = { inputText.value = it },
            onSend = {
                val trimmed = inputText.value.trim()
                if (trimmed.isNotEmpty()) {
                    onSend(trimmed)
                    inputText.value = ""
                }
            }
        )
    }
}

@Composable
private fun GeminiStyleCommentInputContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = CommentInputColors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = colors.container,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = mDimens.macro8 + mDimens.micro2)
                .padding(
                    start = mDimens.macro1,
                    end = mDimens.micro3,
                    top = mDimens.micro3,
                    bottom = mDimens.micro3,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.content) {
                content()
            }
        }
    }
}

@Composable
private fun RowScope.GeminiStyleCommentInputContent(
    valueProvider: () -> String,
    isSendVisibleProvider: () -> Boolean,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    InputTextField(
        valueProvider = valueProvider,
        onValueChange = onValueChange,
        modifier = Modifier
            .weight(1f)
            .padding(
                vertical = mDimens.micro4,
                horizontal = mDimens.micro1,
            )
    )

    SendButtonAnimatedContainer(isVisibleProvider = isSendVisibleProvider) {
        SendButton(onClick = onSend)
    }
}

@Composable
private fun InputTextField(
    valueProvider: () -> String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val value = valueProvider()
    val contentColor = LocalContentColor.current

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        textStyle = mTypography.bodyLarge.copy(
            color = contentColor,
            fontFamily = gFlexFontFamily()
        ),
        cursorBrush = SolidColor(mColors.primary),
        maxLines = 4,
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    InputPlaceholderText()
                }
                innerTextField()
            }
        }
    )
}

@Composable
private fun InputPlaceholderText() {
    val contentColor = LocalContentColor.current

    Text(
        text = stringResource(Res.string.write_comment_label),
        style = mTypography.bodyLarge.copy(
            color = contentColor.copy(alpha = 0.75f),
            fontFamily = gFlexFontFamily()
        )
    )
}

@Composable
private fun SendButtonAnimatedContainer(
    isVisibleProvider: () -> Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = isVisibleProvider(),
        enter = fadeIn(animationSpec = mMotion.nonSpatialFastSpec()) +
                scaleIn(initialScale = 0.7f, animationSpec = mMotion.fastSpatialSpec()),
        exit = fadeOut(animationSpec = mMotion.nonSpatialExtraFastSpec()) +
                scaleOut(targetScale = 0.7f, animationSpec = mMotion.fastSpatialSpec()),
        modifier = modifier,
        content = content
    )
}

@Composable
private fun SendButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SendButtonContainer(onClick, modifier) {
        SendButtonContent()
    }

@Composable
private fun SendButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = SendButtonColors

    Box(
        modifier = modifier
            .padding(start = mDimens.micro4)
            .size(mDimens.macro6)
            .clip(CircleShape)
            .background(colors.container)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) {
            content()
        }
    }
}

@Composable
private fun SendButtonContent() =
    EchoFlowIcon(
        imageVector = BrokenSolar.ArrowsAction.ArrowToTopLeft,
        tint = LocalContentColor.current,
        modifier = Modifier.size(mDimens.macro1)
    )