package io.github.tarekbohdima.cinescope.core.database

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.WatchStatus
import kotlinx.coroutines.flow.Flow

/** The watchlist stored on the device, in domain types; the Room side stays internal. */
interface WatchlistLocalDataSource {
    /** The movies with [status], most recently added first, updated as the list changes. */
    fun movies(status: WatchStatus): Flow<List<Movie>>

    /** Movie [movieId]'s status, or null when it isn't on the watchlist. */
    fun status(movieId: Int): Flow<WatchStatus?>

    /** Puts [movie] on the watchlist with [status], or moves it there, as of [addedAtMillis]. */
    suspend fun set(movie: Movie, status: WatchStatus, addedAtMillis: Long)

    suspend fun remove(movieId: Int)

    /** Removes every movie with [status]. */
    suspend fun clear(status: WatchStatus)
}
