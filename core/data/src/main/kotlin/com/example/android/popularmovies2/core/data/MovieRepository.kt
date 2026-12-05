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

/**
 * The TMDb catalog (remote, read-only). ViewModels depend on this interface; the implementation is
 * internal to `:core:data` and bound by Hilt. Favorites are a separate concern:
 * [FavoritesRepository].
 */
interface MovieRepository {
    suspend fun movies(category: MovieCategory): List<Movie>

    suspend fun reviews(movieId: Int): List<Review>

    suspend fun trailers(movieId: Int): List<Trailer>
}
