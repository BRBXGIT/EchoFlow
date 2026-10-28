package com.brbx.player.view_model

import com.brbx.feature_common.view_model.EchoFlowIntentDelegate
import com.brbx.feature_common.view_model.EchoFlowMviDelegate
import com.brbx.feature_common.view_model.EchoFlowMviScope
import com.brbx.mvi_core.contracts.MviDelegate
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiPlayerState

internal typealias PlayerMviScope = EchoFlowMviScope<UiPlayerState, PlayerIntent, Unit>

internal interface PlayerIntentDelegate<in Intent : PlayerIntent> :
        EchoFlowIntentDelegate<UiPlayerState, Intent, Unit>

internal interface PlayerMviDelegate : EchoFlowMviDelegate<UiPlayerState, PlayerIntent, Unit>