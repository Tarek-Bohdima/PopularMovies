package io.github.tarekbohdima.cinescope.core.database

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.WatchStatus

// Room ↔ domain mappers. Only this module sees MovieEntity; everything above it gets Movie.

internal fun MovieEntity.toDomain(): Movie = Movie(
    movieId = tmdbId,
    originalTitle = originalTitle,
    posterPath = posterPath,
    backdropPath = backdropPath,
    overview = overview,
    voteAverage = voteAverage,
    releaseDate = releaseDate,
    isFavorite = true,
)

internal fun Movie.toEntity(): MovieEntity = MovieEntity(
    id = 0L,
    tmdbId = movieId,
    originalTitle = originalTitle,
    posterPath = posterPath,
    backdropPath = backdropPath,
    overview = overview,
    voteAverage = voteAverage,
    releaseDate = releaseDate,
)

internal fun WatchlistEntity.toDomain(): Movie = Movie(
    movieId = tmdbId,
    originalTitle = originalTitle,
    posterPath = posterPath,
    backdropPath = backdropPath,
    overview = overview,
    voteAverage = voteAverage,
    releaseDate = releaseDate,
)

internal fun Movie.toWatchlistEntity(status: WatchStatus, addedAtMillis: Long) = WatchlistEntity(
    tmdbId = movieId,
    status = status.name,
    addedAtMillis = addedAtMillis,
    originalTitle = originalTitle,
    posterPath = posterPath,
    backdropPath = backdropPath,
    overview = overview,
    voteAverage = voteAverage,
    releaseDate = releaseDate,
)
