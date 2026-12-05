package com.example.android.popularmovies2.core.database

import com.example.android.popularmovies2.core.model.Movie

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
