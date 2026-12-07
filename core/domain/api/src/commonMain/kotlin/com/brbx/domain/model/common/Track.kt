package com.brbx.domain.model.common

import com.brbx.domain.model.enums.ArtworkSize
import com.brbx.domain.model.enums.ScTrackAccess
import com.brbx.domain.model.enums.toArtworkUrl

data class Track(
    val urn: String,
    val title: String,
    val description: String?,
    val artworkUrl: String?,
    val access: ScTrackAccess,
    val duration: Long?,
    val user: User?,
) {
    val mediumResArtworkUrl: String?
        get() = (artworkUrl ?: user?.avatarUrl)?.toArtworkUrl(size = ArtworkSize.MEDIUM)

    val highResArtworkUrl: String?
        get() = (artworkUrl ?: user?.avatarUrl)?.toArtworkUrl(size = ArtworkSize.LARGE)
}
