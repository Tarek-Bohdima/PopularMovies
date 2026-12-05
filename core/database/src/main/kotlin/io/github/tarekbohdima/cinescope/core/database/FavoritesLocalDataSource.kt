package io.github.tarekbohdima.cinescope.core.database

import io.github.tarekbohdima.cinescope.core.model.Movie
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
