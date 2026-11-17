package com.brbx.feature_common.view_model

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

fun <State, T> EchoFlowViewModel<State, *, *>.selectFlow(selector: (State) -> T): Flow<T> =
    state.map(selector).distinctUntilChanged()