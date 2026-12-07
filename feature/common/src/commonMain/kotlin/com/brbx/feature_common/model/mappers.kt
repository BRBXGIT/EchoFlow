package com.brbx.feature_common.model

import com.brbx.design_system.components.components.TrackItem
import com.brbx.domain.model.base.ItemsCollection
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.User
import com.brbx.domain.model.enums.ScTrackAccess
import com.brbx.domain.pagination.PaginationState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

fun Track.toUi(): TrackItem =
    TrackItem(
        playable = (access == ScTrackAccess.Playable) || (access == ScTrackAccess.Preview),
        urn = urn,
        title = title,
        poster = mediumResArtworkUrl,
        artist = user?.name,
    )

fun List<Track>.toUi(): ImmutableList<TrackItem> =
    this.map { it.toUi() }.toPersistentList()

fun PaginationState<Track>.toUi(): UiPaginationState<TrackItem> =
    toUi(itemsMapper = { it.toUi() })

fun ItemsCollection<Track>.toUi(): LoadingCollection<TrackItem> =
    toUi(itemsMapper = { it.toUi() })

fun User.toUi(): UiUser =
    UiUser(
        permalink = permalink,
        urn = urn,
        name = name,
        avatarUrl = avatarUrl
    )