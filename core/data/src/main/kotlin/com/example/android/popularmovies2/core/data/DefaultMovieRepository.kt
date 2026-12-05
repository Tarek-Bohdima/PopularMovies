/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.data

import com.example.android.popularmovies2.core.model.Movie
import com.example.android.popularmovies2.core.model.MovieCategory
import com.example.android.popularmovies2.core.model.Review
import com.example.android.popularmovies2.core.model.Trailer
import com.example.android.popularmovies2.core.network.MovieNetworkDataSource
import javax.inject.Inject

/**
 * [MovieRepository] backed by the network data source (a facade over `:core:network`, which
 * callers never see). This is where a cache would go.
 */
internal class DefaultMovieRepository @Inject constructor(
    private val network: MovieNetworkDataSource,
) : MovieRepository {
    override suspend fun movies(category: MovieCategory): List<Movie> = network.movies(category)

    override suspend fun reviews(movieId: Int): List<Review> = network.reviews(movieId)

    override suspend fun trailers(movieId: Int): List<Trailer> = network.trailers(movieId)
}
