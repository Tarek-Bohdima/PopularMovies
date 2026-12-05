/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.database

import com.example.android.popularmovies2.core.model.Movie
import kotlinx.coroutines.flow.Flow

/**
 * Favorite movies stored on the device, in domain types. The only public type of
 * `:core:database`: the Room database, DAO, entity and implementation are internal.
 */
interface FavoritesLocalDataSource {
    fun favorites(): Flow<List<Movie>>

    /** Whether a movie with TMDb id [movieId] is a favorite, updated as favorites change. */
    fun isFavorite(movieId: Int): Flow<Boolean>

    suspend fun add(movie: Movie)

    suspend fun remove(movieId: Int)

    suspend fun clear()
}
