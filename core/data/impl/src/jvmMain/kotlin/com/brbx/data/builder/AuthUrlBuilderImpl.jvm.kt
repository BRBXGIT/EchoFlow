package com.brbx.data.builder

import com.brbx.network.constants.ScOAuthContract

internal actual fun ScAuthUrlBuilderImpl.platformState(state: String): String {
    val marker = ScOAuthContract.DesktopStateMarker
    return state.dropLast(n = marker.length) + marker
}
