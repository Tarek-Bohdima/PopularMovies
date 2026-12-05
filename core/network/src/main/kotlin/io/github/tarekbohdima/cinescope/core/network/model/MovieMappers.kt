package io.github.tarekbohdima.cinescope.core.network.model

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer

// Wire → domain mappers. Only this module sees the DTOs; everything above it gets domain types.

internal fun MovieDto.toDomain(): Movie = Movie(
    movieId = tmdbId,
    originalTitle = originalTitle.orEmpty(),
    posterPath = posterPath.orEmpty(),
    backdropPath = backdropPath.orEmpty(),
    overview = overview.orEmpty(),
    voteAverage = voteAverage ?: 0.0,
    releaseDate = releaseDate.orEmpty(),
    isFavorite = false,
)

internal fun ReviewDto.toDomain(): Review = Review(
    commentId = commentId,
    author = author,
    content = content,
    reviewUrl = reviewUrl,
)

internal fun TrailerDto.toDomain(): Trailer = Trailer(
    trailerId = trailerId,
    key = key,
    site = site,
    type = type,
    name = name,
)
