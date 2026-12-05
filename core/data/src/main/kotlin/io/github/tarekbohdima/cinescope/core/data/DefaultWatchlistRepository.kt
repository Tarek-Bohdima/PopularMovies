package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.database.WatchlistLocalDataSource
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.WatchStatus
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/**
 * [WatchlistRepository] over the local data source. Each status change is stamped with [clock]'s
 * time, so a movie just marked watched leads the "Watched" list.
 */
internal class DefaultWatchlistRepository @Inject constructor(
    private val local: WatchlistLocalDataSource,
    private val clock: Clock,
) : WatchlistRepository {
    override fun movies(status: WatchStatus): Flow<List<Movie>> = local.movies(status)

    override fun status(movieId: Int): Flow<WatchStatus?> = local.status(movieId)

    override suspend fun setStatus(movie: Movie, status: WatchStatus?) {
        if (status == null) {
            local.remove(movie.movieId)
        } else {
            local.set(movie, status, clock.millis())
        }
    }

    override suspend fun clear(status: WatchStatus) = local.clear(status)
}
