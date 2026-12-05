package com.example.android.popularmovies2.core.testing

import com.example.android.popularmovies2.core.model.Movie

private const val SAMPLE_VOTE_AVERAGE = 7.5

/** A network-shaped [Movie] (isFavorite = false) with values derived from [id]. */
fun sampleMovie(id: Int) = Movie(
    movieId = id,
    originalTitle = "title-$id",
    posterPath = "/p$id.jpg",
    backdropPath = "/b$id.jpg",
    overview = "overview $id",
    voteAverage = SAMPLE_VOTE_AVERAGE,
    releaseDate = "2024-01-01",
    isFavorite = false,
)
