package com.brbx.player.view_model

import com.brbx.feature_common.view_model.EchoFlowIntentDelegate
import com.brbx.feature_common.view_model.EchoFlowMviDelegate
import com.brbx.feature_common.view_model.EchoFlowMviScope
import com.brbx.mvi_core.contracts.MviDelegate
import com.brbx.mvi_core.helpers.stateFlow
import com.brbx.player.model.CommentsState
import com.brbx.player.model.ControlsState
import com.brbx.player.model.PlaybackProgress
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.TrackLyricsState
import com.brbx.player.model.UiPlayerState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal typealias PlayerMviScope = EchoFlowMviScope<UiPlayerState, PlayerIntent, Unit>

internal typealias AnyPlayerDelegate = MviDelegate<UiPlayerState, *, *, *>

internal interface PlayerIntentDelegate<in Intent : PlayerIntent> :
    EchoFlowIntentDelegate<UiPlayerState, Intent, Unit>

internal interface PlayerMviDelegate : EchoFlowMviDelegate<UiPlayerState, PlayerIntent, Unit>

internal fun <T> AnyPlayerDelegate.selectFlow(selector: (UiPlayerState) -> T): Flow<T> =
    stateFlow.map(selector).distinctUntilChanged()

internal fun AnyPlayerDelegate.stateFlowMappedByUrn(): Flow<String?> =
    selectFlow { it.currentTrackUrn }

internal fun AnyPlayerDelegate.reduceControls(block: ControlsState.() -> ControlsState) =
    mviScope.reduce { updateControls(block) }

internal fun AnyPlayerDelegate.reduceComments(block: CommentsState.() -> CommentsState) =
    mviScope.reduce { updateComments(block) }

internal fun AnyPlayerDelegate.reduceProgress(block: PlaybackProgress.() -> PlaybackProgress) =
    mviScope.reduce { updateProgress(block) }

internal fun AnyPlayerDelegate.reduceLyrics(block: TrackLyricsState.() -> TrackLyricsState) =
    mviScope.reduce { updateLyrics(block) }
