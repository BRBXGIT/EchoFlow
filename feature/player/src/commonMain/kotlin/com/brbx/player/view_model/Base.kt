package com.brbx.player.view_model

import com.brbx.feature_common.view_model.EchoFlowIntentDelegate
import com.brbx.feature_common.view_model.EchoFlowMviDelegate
import com.brbx.feature_common.view_model.EchoFlowMviScope
import com.brbx.mvi_core.helpers.stateFlow
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiPlayerState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal typealias PlayerMviScope = EchoFlowMviScope<UiPlayerState, PlayerIntent, Unit>

internal interface PlayerIntentDelegate<in Intent : PlayerIntent> :
        EchoFlowIntentDelegate<UiPlayerState, Intent, Unit>

internal interface PlayerMviDelegate : EchoFlowMviDelegate<UiPlayerState, PlayerIntent, Unit>



internal fun <T> PlayerMviDelegate.stateFlowDistinctMapped(transform: suspend (UiPlayerState) -> T) = stateFlow
        .map(transform)
        .distinctUntilChanged()

internal fun PlayerMviDelegate.stateFlowMappedByUrn() = stateFlowDistinctMapped { it.currentTrack?.urn }