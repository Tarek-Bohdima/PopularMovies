package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.WatchStatus
import kotlinx.coroutines.flow.Flow

/** The movies the user wants to watch or has watched (local, works offline). */
interface WatchlistRepository {
    /** The movies with [status], most recently added first. */
    fun movies(status: WatchStatus): Flow<List<Movie>>

    /** Movie [movieId]'s status (TMDb id), or null when it isn't on the watchlist. */
    fun status(movieId: Int): Flow<WatchStatus?>

    /** Puts [movie] on the watchlist with [status], or moves it there; null takes it off. */
    suspend fun setStatus(movie: Movie, status: WatchStatus?)

    /** Takes every movie with [status] off the watchlist. */
    suspend fun clear(status: WatchStatus)
}
