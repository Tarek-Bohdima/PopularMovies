package io.github.tarekbohdima.cinescope.core.database

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.WatchStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [WatchlistLocalDataSource] over Room; maps entities to domain types at this edge. */
internal class RoomWatchlistLocalDataSource @Inject constructor(private val dao: WatchlistDao) :
    WatchlistLocalDataSource {
    override fun movies(status: WatchStatus): Flow<List<Movie>> =
        dao.entries(status.name).map { list -> list.map(WatchlistEntity::toDomain) }

    override fun status(movieId: Int): Flow<WatchStatus?> =
        dao.status(movieId).map { it?.toWatchStatus() }

    override suspend fun set(movie: Movie, status: WatchStatus, addedAtMillis: Long) =
        dao.upsert(movie.toWatchlistEntity(status, addedAtMillis))

    override suspend fun remove(movieId: Int) = dao.delete(movieId)

    override suspend fun clear(status: WatchStatus) = dao.deleteAll(status.name)
}

/** A status this version doesn't know (written by a newer one) reads as "not on the list". */
private fun String.toWatchStatus(): WatchStatus? = WatchStatus.entries.firstOrNull {
    it.name == this
}
