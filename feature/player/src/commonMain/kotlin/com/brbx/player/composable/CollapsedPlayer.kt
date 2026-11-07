package com.brbx.player.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.components.EchoFlowIcon
import com.brbx.design_system.components.components.EchoFlowRemoteImage
import com.brbx.design_system.components.components.EllipsedText
import com.brbx.design_system.components.components.MarqueeText
import com.brbx.design_system.theme.gFlexFontFamily
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mTypography
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.isPlaying
import com.brbx.feature_common.utils.asString
import com.brbx.feature_common.utils.raw
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.PlayerTrack
import dev.chiksmedina.solar.BoldSolar
import dev.chiksmedina.solar.bold.VideoAudioSound
import dev.chiksmedina.solar.bold.videoaudiosound.Pause
import dev.chiksmedina.solar.bold.videoaudiosound.Play
import dev.chiksmedina.solar.bold.videoaudiosound.SkipNext
import dev.chiksmedina.solar.bold.videoaudiosound.SkipPrevious

internal val CollapsedContainerColor @Composable get() = mColors.primaryContainer

@Composable
internal fun CollapsedPlayer(
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
    onExpandClick: () -> Unit,
    dispatchIntent: (PlayerIntent) -> Unit,
) =
    PlayerContainer(
        modifier = modifier.clickable(onClick = onExpandClick),
    ) {
        Poster(trackProvider)
        TrackLabels(
            trackProvider = trackProvider,
            modifier = Modifier.weight(1f),
        )
        Buttons(
            trackProvider = trackProvider,
            onPreviousClick = { dispatchIntent(PlayerIntent.Seek.SkipToPrevious) },
            onPlayPauseClick = { dispatchIntent(PlayerIntent.TogglePlaying) },
            onNextClick = { dispatchIntent(PlayerIntent.Seek.SkipToNext) },
        )
    }

@Composable
private fun PlayerContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro8),
        modifier = modifier
            .clip(CircleShape)
            .background(CollapsedContainerColor)
            .padding(all = mDimens.micro8),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onPrimaryContainer) {
            content()
        }
    }

@Composable
private fun Poster(
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
) {
    val poster by remember(trackProvider) {
        derivedStateOf { trackProvider().poster }
    }
    EchoFlowRemoteImage(
        model = poster,
        modifier = modifier
            .size(mDimens.macro7)
            .clip(CircleShape)
            .background(color = mColors.surfaceContainerHighest),
    )
}

@Composable
private fun TrackLabels(
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
) =
    Column(modifier) {
        TrackLabelsContent(trackProvider)
    }

@Composable
private fun TrackLabelsContent(
    trackProvider: () -> PlayerTrack,
) {
    val title by remember(trackProvider) {
        derivedStateOf { trackProvider().title }
    }
    val author by remember(trackProvider) {
        derivedStateOf { trackProvider().author }
    }

    val contentColor = LocalContentColor.current
    val titleColorProducer = remember(contentColor) { ColorProducer { contentColor } }
    val authorColorProducer = remember(contentColor) {
        val alphaColor = contentColor.copy(alpha = 0.7f)
        ColorProducer { alphaColor }
    }

    val fontFamily = gFlexFontFamily()
    val baseTitleStyle = mTypography.bodyLarge
    val titleStyle = remember(baseTitleStyle, fontFamily) {
        baseTitleStyle.copy(fontWeight = FontWeight.Bold, fontFamily = fontFamily)
    }
    val baseAuthorStyle = mTypography.labelLarge
    val authorStyle = remember(baseAuthorStyle, fontFamily) {
        baseAuthorStyle.copy(fontFamily = fontFamily)
    }

    MarqueeText(
        text = title,
        color = titleColorProducer,
        style = titleStyle,
    )
    EllipsedText(
        text = author.asString(),
        color = authorColorProducer,
        style = authorStyle,
    )
}

@Composable
private fun Buttons(
    trackProvider: () -> PlayerTrack,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    ButtonsContainer(modifier) {
        ButtonsContent(
            trackProvider = trackProvider,
            onPreviousClick = onPreviousClick,
            onPlayPauseClick = onPlayPauseClick,
            onNextClick = onNextClick,
        )
    }

@Composable
private fun ButtonsContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        content = content,
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro4),
    )

@Composable
private fun ButtonsContent(
    trackProvider: () -> PlayerTrack,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    PreviousButton(onClick = onPreviousClick)
    PlayPauseButton(trackProvider = trackProvider, onClick = onPlayPauseClick)
    NextButton(onClick = onNextClick)
}

@Composable
private fun PlayPauseButton(
    trackProvider: () -> PlayerTrack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    PlayPauseButtonContainer(
        onClick = onClick,
        modifier = modifier,
    ) {
        PlayPauseButtonContent(trackProvider = trackProvider)
    }

@Composable
private fun PlayPauseButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(mDimens.macro6)
            .clip(CircleShape)
            .background(mColors.primary)
            .clickable(onClick = onClick),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onPrimary) {
            content()
        }
    }

@Composable
private fun PlayPauseButtonContent(
    trackProvider: () -> PlayerTrack,
) {
    val isPlaying by remember(trackProvider) {
        derivedStateOf { trackProvider().status.isPlaying() }
    }
    EchoFlowIcon(
        imageVector = if (isPlaying) BoldSolar.VideoAudioSound.Pause else BoldSolar.VideoAudioSound.Play,
        tint = LocalContentColor.current,
        modifier = Modifier
            .size(mDimens.macro1)
            .padding(mDimens.micro1),
    )
}

@Composable
private fun PreviousButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    MediaIconButton(
        imageVector = BoldSolar.VideoAudioSound.SkipPrevious,
        onClick = onClick,
        modifier = modifier,
    )

@Composable
private fun NextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    MediaIconButton(
        imageVector = BoldSolar.VideoAudioSound.SkipNext,
        onClick = onClick,
        modifier = modifier,
    )

@Composable
private fun MediaIconButton(
    imageVector: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    MediaIconButtonContainer(onClick, modifier) {
        MediaIconButtonContent(imageVector = imageVector)
    }

@Composable
private fun MediaIconButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(mDimens.macro4)
            .clip(CircleShape)
            .background(mColors.onPrimary)
            .clickable(onClick = onClick),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onPrimaryContainer) {
            content()
        }
    }

@Composable
private fun MediaIconButtonContent(
    imageVector: ImageVector,
) =
    EchoFlowIcon(
        imageVector = imageVector,
        tint = LocalContentColor.current,
        modifier = Modifier
            .size(mDimens.micro8)
            .padding(mDimens.micro1),
    )

@EchoFlowPreview
@Composable
private fun CollapsedPlayerPreview() =
    CollapsedPlayer(
        onExpandClick = {},
        trackProvider = {
            PlayerTrack(
                status = PlaybackStatus.Playing,
                poster = "",
                title = "143 ways to lose your self",
                author = raw("usedcvnt"),
                id = 0,
            )
        },
        modifier = Modifier.fillMaxWidth(),
        dispatchIntent = {},
    )