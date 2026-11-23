package com.brbx.data.common

import com.brbx.domain.model.base.ItemsCollection
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.User
import com.brbx.domain.model.enums.RequestException
import com.brbx.network.model.base.CollectionDto
import com.brbx.network.model.base.PaginatedDto
import com.brbx.network.model.common.TrackDto
import com.brbx.network.model.common.UserDto

internal fun <DTO, DOMAIN> CollectionDto<DTO>.toDomain(
    mapper: (DTO) -> DOMAIN,
): ItemsCollection<DOMAIN> = ItemsCollection(collection.map(transform = mapper))

internal fun <DTO, DOMAIN> PaginatedDto<DTO>.toDomain(
    mapper: (DTO) -> DOMAIN,
): ItemsCollection<DOMAIN> = ItemsCollection(collection.map(transform = mapper))

internal fun TrackDto.toDomain(): Track =
    Track(
        urn = urn,
        title = title,
        artworkUrl = artworkUrl,
        description = description,
        streamable = streamable,
        duration = durationMs,
        user = user?.toDomain(),
    )

internal fun UserDto.toDomain(): User =
    User(
        permalink = permalink,
        urn = urn,
        name = username,
        avatarUrl = avatarUrl,
    )

internal fun Int.toRequestException(): RequestException = when (this) {
    401, 403 -> RequestException.Unauthorized
    409 -> RequestException.Conflict
    413 -> RequestException.PayloadTooLarge
    429 -> RequestException.TooManyRequests
    else -> RequestException.Unknown
}