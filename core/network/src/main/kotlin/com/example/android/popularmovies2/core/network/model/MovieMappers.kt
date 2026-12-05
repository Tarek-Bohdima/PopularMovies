/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.network.model

import com.example.android.popularmovies2.core.model.Movie
import com.example.android.popularmovies2.core.model.Review
import com.example.android.popularmovies2.core.model.Trailer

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
