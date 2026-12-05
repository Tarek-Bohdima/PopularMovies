package com.example.android.popularmovies2.core.data

import com.example.android.popularmovies2.core.model.Movie
import kotlinx.coroutines.flow.Flow

/** The user's favorite movies (local, works offline). */
interface FavoritesRepository {
    fun favorites(): Flow<List<Movie>>

    /**
     * Whether [movieId] (TMDb id) is a favorite. Compares ids, never `Movie` equality: a network
     * `Movie` (isFavorite = false) and its stored copy (isFavorite = true) are the same movie.
     */
    fun isFavorite(movieId: Int): Flow<Boolean>

    suspend fun add(movie: Movie)

    suspend fun remove(movie: Movie)

    suspend fun clear()
}
