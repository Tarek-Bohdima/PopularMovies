/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.network

import com.example.android.popularmovies2.core.network.model.MoviesList
import com.example.android.popularmovies2.core.network.model.ReviewsList
import com.example.android.popularmovies2.core.network.model.TrailerList
import retrofit2.http.GET
import retrofit2.http.Path

/** TMDb v3 `movie/` endpoints. The API key is added by [ApiKeyInterceptor], not per call. */
internal interface MovieApi {
    @GET("{path}")
    suspend fun getMoviesByPath(@Path("path") path: String): MoviesList

    @GET("{id}/reviews")
    suspend fun getReviews(@Path("id") movieId: Int): ReviewsList

    @GET("{id}/videos")
    suspend fun getTrailers(@Path("id") movieId: Int): TrailerList
}
