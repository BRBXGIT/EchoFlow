package com.brbx.search

import com.brbx.navigation.TopLevelNavKey
import dev.chiksmedina.solar.BoldSolar
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.bold.Search
import dev.chiksmedina.solar.bold.search.Magnifer
import dev.chiksmedina.solar.broken.Search
import dev.chiksmedina.solar.broken.search.Magnifer
import echoflow.feature.search.api.generated.resources.Res
import echoflow.feature.search.api.generated.resources.search_top_level_key_label
import kotlinx.serialization.Serializable

@Serializable
object SearchRoute : TopLevelNavKey {
    override val textRes = Res.string.search_top_level_key_label
    override val selectedIcon = BoldSolar.Search.Magnifer
    override val unselectedIcon = BrokenSolar.Search.Magnifer
}
