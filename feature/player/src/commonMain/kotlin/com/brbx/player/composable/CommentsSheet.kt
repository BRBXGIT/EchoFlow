package com.brbx.player.composable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.components.ButtonWithIcon
import com.brbx.design_system.components.components.EchoFlowIcon
import com.brbx.design_system.components.components.EchoFlowRemoteImage
import com.brbx.design_system.components.components.EchoFlowSheet
import com.brbx.design_system.components.components.EllipsedText
import com.brbx.design_system.components.containers.PaginatedLazyColumn
import com.brbx.design_system.components.utils.rememberDerivedStateOf
import com.brbx.design_system.components.utils.rememberWith
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes
import com.brbx.design_system.theme.mTypography
import com.brbx.domain.model.enums.RequestException
import com.brbx.feature_common.model.UiPaginationState
import com.brbx.feature_common.utils.asRes
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.SeekWith
import com.brbx.player.model.UiComment
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.broken.Arrows
import dev.chiksmedina.solar.broken.ArrowsAction
import dev.chiksmedina.solar.broken.EssentionalUi
import dev.chiksmedina.solar.broken.MessagesConversation
import dev.chiksmedina.solar.broken.arrows.AltArrowDown
import dev.chiksmedina.solar.broken.arrows.Refresh
import dev.chiksmedina.solar.broken.arrowsaction.ArrowToTopLeft
import dev.chiksmedina.solar.broken.essentionalui.DangerCircle
import dev.chiksmedina.solar.broken.messagesconversation.ChatRoundLine
import echoflow.feature.player.generated.resources.Res
import echoflow.feature.player.generated.resources.comment_hide_replies_label
import echoflow.feature.player.generated.resources.comment_reply_label
import echoflow.feature.player.generated.resources.comment_show_replies_format_label
import echoflow.feature.player.generated.resources.comments_empty_description
import echoflow.feature.player.generated.resources.comments_empty_title
import echoflow.feature.player.generated.resources.comments_load_error_description
import echoflow.feature.player.generated.resources.comments_load_error_title
import echoflow.feature.player.generated.resources.comments_reload_label
import echoflow.feature.player.generated.resources.post_comment_exception_label
import echoflow.feature.player.generated.resources.write_comment_label
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

// =========================================================================
// CONFIGURATION
// =========================================================================

private const val RepliesCollapseThreshold = 4
private val MentionRegex = Regex("@[\\w-]+")

private const val PaginationErrorItemKey = "CommentsList_PaginationErrorItemKey"
private const val PaginationErrorItemType = "CommentsList_PaginationErrorItemType"
private const val PaginationItemType = "CommentsList_PaginationItemType"

// =========================================================================
// COLORS CONFIGURATION
// =========================================================================

private val CommentItemColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.surface,
        content = mColors.onSurface,
    )

private val ReplyItemColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.surfaceContainerLow,
        content = mColors.onSurface,
    )

private val RepliesCommonContainerColor: Color
    @Composable @ReadOnlyComposable get() = mColors.surfaceContainerLowest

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
                onTimestampClick = { timestamp ->
                    dispatchIntent(PlayerIntent.Seek.UpdateSeekingProgress(SeekWith.Timestamp(timestamp)))
                },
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
    val inputState = rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    val shouldRequestFocus = remember { mutableStateOf(false) }

    ClearFocusOnImeHideEffect()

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

    val contentState by rememberDerivedStateOf(paginationStateProvider) {
        paginationStateProvider().toContentState()
    }
    LaunchedEffect(contentState) {
        isInputVisible.value = contentState.defaultInputVisible
    }
    CrossfadeStateContainer(
        contentState = contentState,
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollConnection),
    ) { state ->
        when (state) {
            CommentsContentState.Loading -> CommentsLoadingIndicator(Modifier.fillMaxSize())
            CommentsContentState.Empty -> CommentsEmptyState(Modifier.fillMaxSize())
            CommentsContentState.Error -> CommentsErrorState(
                exceptionProvider = { paginationStateProvider().exception },
                onReloadClick = { dispatchIntent(PlayerIntent.Comments.LoadNext) },
                modifier = Modifier.fillMaxSize(),
            )
            CommentsContentState.List -> CommentsListSection(
                paginationStateProvider = paginationStateProvider,
                onLoadNext = { dispatchIntent(PlayerIntent.Comments.LoadNext) },
                onTimestampClick = onTimestampClick,
                onReplyClick = { permalink ->
                    if (permalink.isNotBlank()) {
                        val replyPrefix = "@$permalink "
                        isInputVisible.value = true
                        inputState.value = TextFieldValue(
                            text = replyPrefix,
                            selection = TextRange(replyPrefix.length),
                        )
                        shouldRequestFocus.value = true
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    FloatingInputOverlay(
        isVisibleProvider = { isInputVisible.value },
        hasErrorProvider = hasPostExceptionProvider,
        inputValueProvider = { inputState.value },
        shouldRequestFocusProvider = { shouldRequestFocus.value },
        onFocusRequested = { shouldRequestFocus.value = false },
        onInputValueChange = { inputState.value = it },
        onSendComment = { dispatchIntent(PlayerIntent.Comments.PostComment(it)) },
        modifier = Modifier.align(Alignment.BottomCenter)
    )
}

@Composable
private fun ClearFocusOnImeHideEffect() {
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val imeInsets = WindowInsets.ime

    LaunchedEffect(imeInsets, density) {
        var wasImeVisible = false
        snapshotFlow { imeInsets.getBottom(density) > 0 }
            .distinctUntilChanged()
            .collect { isImeVisible ->
                if (wasImeVisible && !isImeVisible) {
                    focusManager.clearFocus()
                }
                wasImeVisible = isImeVisible
            }
    }
}

private enum class CommentsContentState {
    Empty,
    Error,
    List {
        override val defaultInputVisible: Boolean get() = false
    },
    Loading {
        override val defaultInputVisible: Boolean get() = false
    };

    open val defaultInputVisible: Boolean get() = true
}

private fun UiPaginationState<UiComment>.toContentState() =
    when {
        isInitialLoading -> CommentsContentState.Loading
        items.isEmpty() && exception != null -> CommentsContentState.Error
        items.isEmpty() -> CommentsContentState.Empty
        else -> CommentsContentState.List
    }

@Composable
private fun CrossfadeStateContainer(
    contentState: CommentsContentState,
    modifier: Modifier = Modifier,
    content: @Composable (CommentsContentState) -> Unit,
) =
    Crossfade(
        targetState = contentState,
        animationSpec = mMotion.nonSpatialFastSpec(),
        modifier = modifier,
    ) { state ->
        content(state)
    }

@Composable
private fun CommentsLoadingIndicator(modifier: Modifier = Modifier) =
    CommentsLoadingIndicatorContainer(modifier) {
        CommentsLoadingIndicatorContent()
    }

@Composable
private fun CommentsLoadingIndicatorContainer(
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
private fun CommentsLoadingIndicatorContent() =
    ContainedLoadingIndicator()

@Composable
private fun CommentsEmptyState(modifier: Modifier = Modifier) =
    CommentsPlaceholderContainer(modifier) {
        CommentsEmptyStateContent()
    }

@Composable
private fun CommentsErrorState(
    exceptionProvider: () -> RequestException?,
    onReloadClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentsPlaceholderContainer(modifier) {
        CommentsErrorStateContent(
            exceptionProvider = exceptionProvider,
            onReloadClick = onReloadClick,
        )
    }

@Composable
private fun CommentsPlaceholderContainer(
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
private fun CommentsStateIconBadge(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) =
    Box(
        modifier = modifier
            .size(size = 56.dp)
            .background(
                color = containerColor,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        EchoFlowIcon(
            imageVector = icon,
            tint = contentColor,
            modifier = Modifier.size(size = mDimens.macro3),
        )
    }

@Composable
private fun CommentsEmptyStateContent() {
    CommentsStateIconBadge(
        icon = BrokenSolar.MessagesConversation.ChatRoundLine,
        containerColor = mColors.primaryContainer,
        contentColor = mColors.onPrimaryContainer,
    )

    Text(
        text = stringResource(Res.string.comments_empty_title),
        style = mTypography.titleMedium.rememberWith {
            copy(fontWeight = FontWeight.SemiBold)
        },
        color = mColors.onSurface,
        textAlign = TextAlign.Center,
    )

    Text(
        text = stringResource(Res.string.comments_empty_description),
        style = mTypography.bodyMedium,
        color = mColors.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun CommentsErrorStateContent(
    exceptionProvider: () -> RequestException?,
    onReloadClick: () -> Unit,
) {
    val colors = ErrorLabelColors
    val exception = exceptionProvider()

    CommentsStateIconBadge(
        icon = BrokenSolar.EssentionalUi.DangerCircle,
        containerColor = colors.container,
        contentColor = colors.content,
    )

    Text(
        text = stringResource(Res.string.comments_load_error_title),
        style = mTypography.titleMedium.rememberWith {
            copy(fontWeight = FontWeight.SemiBold)
        },
        color = mColors.onSurface,
        textAlign = TextAlign.Center,
    )

    Text(
        text = stringResource(
            exception?.asRes() ?: Res.string.comments_load_error_description,
        ),
        style = mTypography.bodyMedium,
        color = mColors.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )

    CommentsReloadButton(
        onClick = onReloadClick,
        modifier = Modifier.padding(top = mDimens.micro2),
    )
}

@Composable
private fun CommentsReloadButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    ButtonWithIcon(
        onClick = onClick,
        icon = BrokenSolar.Arrows.Refresh,
        text = stringResource(Res.string.comments_reload_label),
        iconSize = mDimens.macro1,
        modifier = modifier,
    )

// =========================================================================
// COMMENTS LIST SECTION
// =========================================================================

@Composable
private fun CommentsListSection(
    paginationStateProvider: () -> UiPaginationState<UiComment>,
    onLoadNext: () -> Unit,
    onTimestampClick: (String) -> Unit,
    onReplyClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentsListSectionContainer(
        paginationStateProvider = paginationStateProvider,
        onLoadNext = onLoadNext,
        modifier = modifier,
    ) { comment ->
        CommentItemWithReplies(
            comment = comment,
            onTimestampClick = onTimestampClick,
            onReplyClick = onReplyClick,
        )
    }

@Composable
private fun CommentsListSectionContainer(
    paginationStateProvider: () -> UiPaginationState<UiComment>,
    onLoadNext: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (UiComment) -> Unit,
) {
    val paginationState = paginationStateProvider()
    val hasPaginationError = paginationState.exception != null && !paginationState.isLoadingOrRefreshing

    PaginatedLazyColumn(
        isLoading = paginationState.isLoadingOrRefreshing,
        canLoadNext = !paginationState.endReached && !hasPaginationError,
        onLoadNext = onLoadNext,
        contentPadding = PaddingValues(
            start = mDimens.micro8,
            top = mDimens.micro8,
            end = mDimens.micro8,
            bottom = mDimens.macro8 + mDimens.macro4,
        ),
        verticalArrangement = Arrangement.spacedBy(mDimens.micro5),
        modifier = modifier,
    ) {
        items(
            contentType = { PaginationItemType },
            items = paginationState.items,
            key = { it.id },
        ) { comment ->
            content(comment)
        }

        if (hasPaginationError) {
            item(
                key = PaginationErrorItemKey,
                contentType = PaginationErrorItemType,
            ) {
                CommentsPaginationErrorItem(
                    exception = paginationState.exception,
                    onReloadClick = onLoadNext,
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

// =========================================================================
// PAGINATION ERROR ITEM (SLOT API)
// =========================================================================

@Composable
private fun CommentsPaginationErrorItem(
    exception: RequestException?,
    onReloadClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentsPaginationErrorItemContainer(modifier = modifier) {
        CommentsPaginationErrorItemContent(
            exception = exception,
            onReloadClick = onReloadClick,
        )
    }

@Composable
private fun CommentsPaginationErrorItemContainer(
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
private fun CommentsPaginationErrorItemContent(
    exception: RequestException?,
    onReloadClick: () -> Unit,
) {
    val colors = ErrorLabelColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro3),
    ) {
        EchoFlowIcon(
            imageVector = BrokenSolar.EssentionalUi.DangerCircle,
            tint = colors.content,
            modifier = Modifier.size(mDimens.macro2),
        )
        Text(
            text = stringResource(
                exception?.asRes() ?: Res.string.comments_load_error_title,
            ),
            style = mTypography.bodyMedium.rememberWith {
                copy(fontWeight = FontWeight.Medium)
            },
            color = mColors.onSurface,
        )
    }

    CommentsReloadButton(onClick = onReloadClick)
}

// =========================================================================
// COMMENT ITEM WITH REPLIES SECTION
// =========================================================================

@Composable
private fun CommentItemWithReplies(
    comment: UiComment,
    onTimestampClick: (String) -> Unit,
    onReplyClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentItemWithRepliesContainer(modifier) {
        CommentItemWithRepliesContent(
            comment = comment,
            onTimestampClick = onTimestampClick,
            onReplyClick = onReplyClick,
        )
    }

@Composable
private fun CommentItemWithRepliesContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(mDimens.micro4),
        content = content,
    )

@Composable
private fun CommentItemWithRepliesContent(
    comment: UiComment,
    onTimestampClick: (String) -> Unit,
    onReplyClick: (String) -> Unit,
) {
    RootCommentItemContainer {
        CommentItemContent(
            comment = comment,
            onTimestampClick = onTimestampClick,
            onReplyClick = onReplyClick,
        )
    }

    val replies = comment.replies
    if (replies.isNotEmpty()) {
        CommentRepliesSection(
            repliesProvider = { replies },
            onTimestampClick = onTimestampClick,
            onReplyClick = onReplyClick,
        )
    }
}

// =========================================================================
// REPLIES SECTION (Common Container + Item Container + Toggle)
// =========================================================================

@Composable
private fun CommentRepliesSection(
    repliesProvider: () -> ImmutableList<UiComment>,
    onTimestampClick: (String) -> Unit,
    onReplyClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) =
    RepliesCommonContainer(modifier) {
        RepliesCommonContent(
            repliesProvider = repliesProvider,
            onTimestampClick = onTimestampClick,
            onReplyClick = onReplyClick,
        )
    }

@Composable
private fun RepliesCommonContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = mDimens.macro3),
        shape = mShapes.extraLarge,
        color = RepliesCommonContainerColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(mDimens.micro4)
                .animateContentSize(animationSpec = mMotion.mediumSpatialSpec()),
            verticalArrangement = Arrangement.spacedBy(mDimens.micro3),
            content = content,
        )
    }

@Composable
private fun RepliesCommonContent(
    repliesProvider: () -> ImmutableList<UiComment>,
    onTimestampClick: (String) -> Unit,
    onReplyClick: (String) -> Unit,
) {
    val replies = repliesProvider()
    val totalReplies = replies.size
    val hasManyReplies = totalReplies >= RepliesCollapseThreshold
    var isExpanded by rememberSaveable { mutableStateOf(!hasManyReplies) }

    if (hasManyReplies && !isExpanded) {
        RepliesToggleButton(
            text = pluralStringResource(
                resource = Res.plurals.comment_show_replies_format_label,
                quantity = totalReplies,
                totalReplies
            ),
            isExpandedProvider = { false },
            onClick = { isExpanded = true },
        )
    } else {
        replies.forEach { reply ->
            ReplyItem(
                reply = reply,
                onTimestampClick = onTimestampClick,
                onReplyClick = onReplyClick,
            )
        }

        if (hasManyReplies) {
            RepliesToggleButton(
                text = stringResource(Res.string.comment_hide_replies_label),
                isExpandedProvider = { true },
                onClick = { isExpanded = false },
            )
        }
    }
}

@Composable
private fun ReplyItem(
    reply: UiComment,
    onTimestampClick: (String) -> Unit,
    onReplyClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) =
    ReplyItemContainer(modifier = modifier) {
        ReplyItemContent(
            reply = reply,
            onTimestampClick = onTimestampClick,
            onReplyClick = onReplyClick,
        )
    }

@Composable
private fun RowScope.ReplyItemContent(
    reply: UiComment,
    onTimestampClick: (String) -> Unit,
    onReplyClick: (String) -> Unit,
) {
    CommentItemContent(
        comment = reply,
        onTimestampClick = onTimestampClick,
        onReplyClick = onReplyClick,
    )
}

@Composable
private fun RepliesToggleButton(
    text: String,
    isExpandedProvider: () -> Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    RepliesToggleButtonContainer(onClick, modifier) {
        RepliesToggleButtonContent(text, isExpandedProvider)
    }

@Composable
private fun RepliesToggleButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    ActionPillContainer(
        onClick = onClick,
        contentPadding = PaddingValues(
            horizontal = mDimens.micro4,
            vertical = mDimens.micro2,
        ),
        modifier = modifier,
        content = content,
    )

@Composable
private fun RepliesToggleButtonContent(
    text: String,
    isExpandedProvider: () -> Boolean,
) {
    val isExpanded = isExpandedProvider()
    val arrowRotation = animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = mMotion.fastSpatialSpec(),
    )

    val color = mColors.primary
    val style = mTypography.labelMedium.rememberWith {
        copy(fontWeight = FontWeight.SemiBold)
    }

    EchoFlowIcon(
        imageVector = BrokenSolar.Arrows.AltArrowDown,
        tint = color,
        modifier = Modifier
            .size(mDimens.micro7)
            .graphicsLayer {
                rotationZ = arrowRotation.value
            },
    )
    Text(
        text = text,
        color = color,
        style = style,
    )
}

// =========================================================================
// COMMENT ITEM CONTAINERS (Slot API)
// =========================================================================

@Composable
private fun RootCommentItemContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    CommentSurfaceContainer(
        colorPair = CommentItemColors,
        shape = mShapes.extraLarge,
        contentPadding = PaddingValues(
            horizontal = mDimens.micro7,
            vertical = mDimens.micro6,
        ),
        modifier = modifier,
        content = content,
    )

@Composable
private fun ReplyItemContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    CommentSurfaceContainer(
        colorPair = ReplyItemColors,
        shape = mShapes.large,
        contentPadding = PaddingValues(
            horizontal = mDimens.micro6,
            vertical = mDimens.micro5,
        ),
        modifier = modifier,
        content = content,
    )

@Composable
private fun CommentSurfaceContainer(
    colorPair: ColorPair,
    shape: Shape,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = colorPair.container,
    ) {
        CompositionLocalProvider(LocalContentColor provides colorPair.content) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(mDimens.micro6),
                content = content,
            )
        }
    }

@Composable
private fun ActionPillContainer(
    onClick: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro2),
        content = content,
    )

// =========================================================================
// COMMENT ITEM CONTENT
// =========================================================================

@Composable
private fun RowScope.CommentItemContent(
    comment: UiComment,
    onTimestampClick: (String) -> Unit,
    onReplyClick: (String) -> Unit,
) {
    CommentAvatar(comment.user.avatarUrl)

    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(mDimens.micro2),
    ) {
        CommentHeaderRow(commentProvider = { comment }, onTimestampClick)
        CommentBodyText(comment.body)
        CommentReplyButton(
            onReplyClick = { onReplyClick(comment.user.permalink) }
        )
    }
}

// =========================================================================
// COMMENT ITEM COMPONENTS
// =========================================================================

@Composable
private fun CommentAvatar(
    avatar: String?,
    modifier: Modifier = Modifier,
) =
    EchoFlowRemoteImage(
        model = avatar,
        modifier = modifier
            .size(mDimens.macro6)
            .clip(CircleShape)
            .background(mColors.primaryContainer),
    )

@Composable
private fun CommentHeaderRow(
    commentProvider: () -> UiComment,
    onTimestampClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentHeaderRowContainer(modifier) {
        CommentHeaderRowContent(commentProvider, onTimestampClick)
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
        content = content,
    )

@Composable
private fun RowScope.CommentHeaderRowContent(
    commentProvider: () -> UiComment,
    onTimestampClick: (String) -> Unit,
) {
    CommentAuthorText(
        commentProvider = commentProvider,
        modifier = Modifier.weight(1f, fill = false),
    )
    Spacer(Modifier.width(mDimens.micro8))
    CommentTimestampText(
        commentProvider = commentProvider,
        onClick = { onTimestampClick(commentProvider().timestamp) },
    )
}

@Composable
private fun CommentAuthorText(
    commentProvider: () -> UiComment,
    modifier: Modifier = Modifier,
) {
    val color = mColors.primary
    EllipsedText(
        text = commentProvider().user.name,
        color = ColorProducer { color },
        style = mTypography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
        ),
        modifier = modifier,
    )
}

@Composable
private fun CommentTimestampText(
    commentProvider: () -> UiComment,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentTimestampTextContainer(onClick = onClick, modifier = modifier) {
        CommentTimestampTextContent(commentProvider)
    }

@Composable
private fun CommentTimestampTextContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    ActionPillContainer(
        onClick = onClick,
        contentPadding = PaddingValues(
            horizontal = mDimens.micro3,
            vertical = mDimens.micro1,
        ),
        modifier = modifier,
        content = content,
    )

@Composable
private fun CommentTimestampTextContent(commentProvider: () -> UiComment) {
    val color = mColors.onSurfaceVariant
    EllipsedText(
        text = commentProvider().timestamp,
        color = ColorProducer { color },
        style = mTypography.labelSmall,
    )
}

@Composable
private fun CommentBodyText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val mentionColor = mColors.secondary
    val annotatedString = remember(text, mentionColor) {
        buildAnnotatedString {
            var lastIndex = 0
            MentionRegex.findAll(text).forEach { matchResult ->
                append(text.substring(lastIndex, matchResult.range.first))
                withStyle(
                    SpanStyle(
                        color = mentionColor,
                        fontWeight = FontWeight.SemiBold,
                    ),
                ) {
                    append(matchResult.value)
                }
                lastIndex = matchResult.range.last + 1
            }
            append(text.substring(lastIndex))
        }
    }
    Text(
        text = annotatedString,
        color = LocalContentColor.current,
        style = mTypography.bodyMedium,
        modifier = modifier,
    )
}

@Composable
private fun CommentReplyButton(
    onReplyClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    CommentReplyButtonContainer(onReplyClick, modifier) {
        CommentReplyButtonContent()
    }

@Composable
private fun CommentReplyButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    ActionPillContainer(
        onClick = onClick,
        contentPadding = PaddingValues(
            horizontal = mDimens.micro3,
            vertical = mDimens.micro2,
        ),
        modifier = modifier,
        content = content,
    )

@Composable
private fun CommentReplyButtonContent() {
    val contentColor = mColors.onSurfaceVariant
    EchoFlowIcon(
        imageVector = BrokenSolar.MessagesConversation.ChatRoundLine,
        tint = contentColor,
        modifier = Modifier.size(mDimens.micro7),
    )
    Text(
        text = stringResource(Res.string.comment_reply_label),
        style = mTypography.labelSmall.copy(
            color = contentColor,
            fontWeight = FontWeight.Medium,
        ),
    )
}

// =========================================================================
// FLOATING INPUT OVERLAY & ERRORS
// =========================================================================

@Composable
private fun FloatingInputOverlay(
    isVisibleProvider: () -> Boolean,
    hasErrorProvider: () -> Boolean,
    inputValueProvider: () -> TextFieldValue,
    shouldRequestFocusProvider: () -> Boolean,
    onFocusRequested: () -> Unit,
    onInputValueChange: (TextFieldValue) -> Unit,
    onSendComment: (String) -> Unit,
    modifier: Modifier = Modifier,
) =
    FloatingInputOverlayContainer(isVisibleProvider, modifier) {
        FloatingInputOverlayContent(
            hasErrorProvider = hasErrorProvider,
            inputValueProvider = inputValueProvider,
            shouldRequestFocusProvider = shouldRequestFocusProvider,
            onFocusRequested = onFocusRequested,
            onInputValueChange = onInputValueChange,
            onSendComment = onSendComment,
        )
    }

@Composable
private fun FloatingInputOverlayContainer(
    isVisibleProvider: () -> Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) =
    AnimatedVisibility(
        visible = isVisibleProvider(),
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = mMotion.fastSpatialSpec(),
        ) + fadeIn(animationSpec = mMotion.nonSpatialFastSpec()),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = mMotion.fastSpatialSpec(),
        ) + fadeOut(animationSpec = mMotion.nonSpatialExtraFastSpec()),
        modifier = modifier.fillMaxWidth(),
        content = content,
    )

@Composable
private fun FloatingInputOverlayContent(
    hasErrorProvider: () -> Boolean,
    inputValueProvider: () -> TextFieldValue,
    shouldRequestFocusProvider: () -> Boolean,
    onFocusRequested: () -> Unit,
    onInputValueChange: (TextFieldValue) -> Unit,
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
            ),
    ) {
        CommentInputErrorLabel(isVisibleProvider = hasErrorProvider)
        GeminiStyleCommentInput(
            valueProvider = inputValueProvider,
            shouldRequestFocusProvider = shouldRequestFocusProvider,
            onFocusRequested = onFocusRequested,
            onValueChange = onInputValueChange,
            onSend = onSendComment,
        )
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
    val colors = ErrorLabelColors
    AnimatedVisibility(
        visible = isVisibleProvider(),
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
                ),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.content) {
                content()
            }
        }
    }
}

@Composable
private fun CommentInputErrorLabelContent() {
    val color = LocalContentColor.current
    EchoFlowIcon(
        imageVector = BrokenSolar.EssentionalUi.DangerCircle,
        tint = color,
        modifier = Modifier.size(mDimens.macro1),
    )
    Text(
        color = color,
        text = stringResource(Res.string.post_comment_exception_label),
        style = mTypography.labelMedium.copy(
            fontWeight = FontWeight.Medium,
        ),
    )
}

// =========================================================================
// GEMINI-STYLE COMMENT INPUT
// =========================================================================

@Composable
private fun GeminiStyleCommentInput(
    valueProvider: () -> TextFieldValue,
    shouldRequestFocusProvider: () -> Boolean,
    onFocusRequested: () -> Unit,
    onValueChange: (TextFieldValue) -> Unit,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSendVisible = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        snapshotFlow { valueProvider().text }
            .distinctUntilChanged()
            .collectLatest { text ->
                if (text.isBlank()) {
                    isSendVisible.value = false
                } else {
                    isSendVisible.value = false
                    delay(1000L.milliseconds)
                    isSendVisible.value = true
                }
            }
    }

    GeminiStyleCommentInputContainer(modifier = modifier) {
        GeminiStyleCommentInputContent(
            valueProvider = valueProvider,
            shouldRequestFocusProvider = shouldRequestFocusProvider,
            onFocusRequested = onFocusRequested,
            isSendVisibleProvider = { isSendVisible.value },
            onValueChange = onValueChange,
            onSend = {
                val trimmed = valueProvider().text.trim()
                if (trimmed.isNotEmpty()) {
                    onSend(trimmed)
                    onValueChange(TextFieldValue())
                }
            },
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
    valueProvider: () -> TextFieldValue,
    shouldRequestFocusProvider: () -> Boolean,
    onFocusRequested: () -> Unit,
    isSendVisibleProvider: () -> Boolean,
    onValueChange: (TextFieldValue) -> Unit,
    onSend: () -> Unit,
) {
    InputTextField(
        valueProvider = valueProvider,
        shouldRequestFocusProvider = shouldRequestFocusProvider,
        onFocusRequested = onFocusRequested,
        onValueChange = onValueChange,
        modifier = Modifier
            .weight(1f)
            .padding(
                vertical = mDimens.micro4,
                horizontal = mDimens.micro1,
            ),
    )
    SendButtonAnimatedContainer(isSendVisibleProvider) {
        SendButton(onSend)
    }
}

@Composable
private fun InputTextField(
    valueProvider: () -> TextFieldValue,
    shouldRequestFocusProvider: () -> Boolean,
    onFocusRequested: () -> Unit,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
) {
    val value = valueProvider()
    val shouldRequestFocus = shouldRequestFocusProvider()
    val contentColor = LocalContentColor.current
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(shouldRequestFocus) {
        if (shouldRequestFocus) {
            focusRequester.requestFocus()
            keyboardController?.show()
            onFocusRequested()
        }
    }

    val textStyle = mTypography.bodyLarge.rememberWith(contentColor) {
        copy(color = contentColor)
    }
    val placeholderColor = contentColor.rememberWith { copy(alpha = 0.75f) }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.focusRequester(focusRequester),
        textStyle = textStyle,
        cursorBrush = SolidColor(mColors.primary),
        maxLines = 4,
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.text.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.write_comment_label),
                        style = textStyle.copy(color = placeholderColor),
                    )
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun SendButtonAnimatedContainer(
    isVisibleProvider: () -> Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) =
    AnimatedVisibility(
        visible = isVisibleProvider(),
        enter = fadeIn(animationSpec = mMotion.nonSpatialFastSpec()) +
                scaleIn(initialScale = 0.7f, animationSpec = mMotion.fastSpatialSpec()),
        exit = fadeOut(animationSpec = mMotion.nonSpatialExtraFastSpec()) +
                scaleOut(targetScale = 0.7f, animationSpec = mMotion.fastSpatialSpec()),
        modifier = modifier,
        content = content,
    )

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
        modifier = Modifier.size(mDimens.macro1),
    )

// =========================================================================
// PREVIEWS
// =========================================================================

@EchoFlowPreview
@Composable
private fun CommentsErrorStatePreview() =
    CommentsErrorState(
        exceptionProvider = { RequestException.Internet },
        onReloadClick = {},
    )

@EchoFlowPreview
@Composable
private fun CommentsPaginationErrorItemPreview() =
    CommentsPaginationErrorItem(
        exception = RequestException.ServerError,
        onReloadClick = {},
    )