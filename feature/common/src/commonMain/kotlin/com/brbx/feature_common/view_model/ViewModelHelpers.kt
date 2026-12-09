package com.brbx.feature_common.view_model

import com.brbx.mvi_core.contracts.MviDelegate
import com.brbx.mvi_core.helpers.stateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

fun <State, T> EchoFlowViewModel<State, *, *>.selectFlow(selector: (State) -> T): Flow<T> =
    state.map(selector).distinctUntilChanged()

fun <State, T> MviDelegate<State, *, *, *>.selectFlow(selector: (State) -> T): Flow<T> =
    stateFlow.map(selector).distinctUntilChanged()