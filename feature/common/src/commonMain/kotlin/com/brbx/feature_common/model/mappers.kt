package com.brbx.feature_common.model

import com.brbx.design_system.components.components.TrackAccess
import com.brbx.design_system.components.components.TrackItem
import com.brbx.domain.model.base.ItemsCollection
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.User
import com.brbx.domain.model.enums.ScTrackAccess
import com.brbx.domain.pagination.PaginationState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

fun Track.toTrackItem(): TrackItem =
    TrackItem(
        urn = urn,
        access = access.toUi(),
        title = title,
        poster = mediumResArtworkUrl,
        artist = user?.name,
    )

private fun ScTrackAccess.toUi(): TrackAccess = when (this) {
    ScTrackAccess.Playable -> TrackAccess.Playable
    ScTrackAccess.Preview -> TrackAccess.Preview
    ScTrackAccess.Blocked -> TrackAccess.Blocked
}

fun List<Track>.toTrackItem(): ImmutableList<TrackItem> =
    this.map { it.toTrackItem() }.toPersistentList()

fun PaginationState<Track>.toTrackItem(): UiPaginationState<TrackItem> =
    toTrackItem(itemsMapper = { it.toTrackItem() })

fun ItemsCollection<Track>.toTrackItem(): LoadingCollection<TrackItem> =
    toTrackItem(itemsMapper = { it.toTrackItem() })

fun User.toTrackItem(): UiUser =
    UiUser(
        permalink = permalink,
        urn = urn,
        name = name,
        avatarUrl = avatarUrl
    )