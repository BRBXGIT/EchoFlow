package com.brbx.data.common

import com.brbx.domain.model.base.ItemsCollection
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.User
import com.brbx.domain.model.enums.RequestError
import com.brbx.domain.model.enums.ScTrackAccess
import com.brbx.network.model.base.ScCollectionDto
import com.brbx.network.model.base.ScPaginatedDto
import com.brbx.network.model.common.ScTrackDto
import com.brbx.network.model.common.ScUserDto

internal fun <DTO, DOMAIN> ScCollectionDto<DTO>.toDomain(
    mapper: (DTO) -> DOMAIN,
): ItemsCollection<DOMAIN> = ItemsCollection(collection.map(transform = mapper))

internal fun <DTO, DOMAIN> ScPaginatedDto<DTO>.toDomain(
    mapper: (DTO) -> DOMAIN,
): ItemsCollection<DOMAIN> = ItemsCollection(collection.map(transform = mapper))

internal fun ScTrackDto.toDomain(): Track =
    Track(
        urn = urn,
        title = title,
        artworkUrl = artworkUrl,
        description = description,
        access = access.toScTrackAccess(),
        duration = durationMs,
        user = user?.toDomain(),
    )

internal fun ScUserDto.toDomain(): User =
    User(
        permalink = permalink,
        urn = urn,
        name = username,
        avatarUrl = avatarUrl,
    )

internal fun Int.toRequestError(): RequestError = when (this) {
    401, 403 -> RequestError.Unauthorized
    404 -> RequestError.NotFound
    409 -> RequestError.Conflict
    413 -> RequestError.PayloadTooLarge
    429 -> RequestError.TooManyRequests
    else -> RequestError.Unknown
}

private fun String.toScTrackAccess() =
    when (this) {
        "playable" -> ScTrackAccess.Playable
        "preview" -> ScTrackAccess.Preview
        else -> ScTrackAccess.Blocked
    }