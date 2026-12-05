package io.github.tarekbohdima.cinescope.core.database

import io.github.tarekbohdima.cinescope.core.model.WatchStatus
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class RoomWatchlistLocalDataSourceTest {
    private val dao = mock<WatchlistDao>()
    private val source = RoomWatchlistLocalDataSource(dao)

    @Test
    fun movies_queriesTheStatusAndMapsToDomain() = runTest {
        whenever(dao.entries("WANT_TO_WATCH")).thenReturn(flowOf(listOf(entry(1), entry(2))))
        val emitted = source.movies(WatchStatus.WANT_TO_WATCH).toList().single()
        assertEquals(listOf(sampleMovie(1), sampleMovie(2)), emitted)
    }

    @Test
    fun status_mapsNamesAndAbsence() = runTest {
        whenever(dao.status(1)).thenReturn(flowOf("WATCHED", null, "SOMETHING_NEWER"))
        assertEquals(listOf(WatchStatus.WATCHED, null, null), source.status(1).toList())
    }

    @Test
    fun set_upsertsACopyOfTheMovie() = runTest {
        source.set(sampleMovie(3), WatchStatus.WATCHED, addedAtMillis = 42)
        verify(dao).upsert(entry(3, status = "WATCHED", addedAt = 42))
    }

    @Test
    fun remove_deletesByTmdbId() = runTest {
        source.remove(3)
        verify(dao).delete(3)
    }

    @Test
    fun clear_deletesOneStatus() = runTest {
        source.clear(WatchStatus.WANT_TO_WATCH)
        verify(dao).deleteAll("WANT_TO_WATCH")
    }

    private fun entry(id: Int, status: String = "WANT_TO_WATCH", addedAt: Long = 0) =
        sampleMovie(id).let {
            WatchlistEntity(
                tmdbId = it.movieId,
                status = status,
                addedAtMillis = addedAt,
                originalTitle = it.originalTitle,
                posterPath = it.posterPath,
                backdropPath = it.backdropPath,
                overview = it.overview,
                voteAverage = it.voteAverage,
                releaseDate = it.releaseDate,
            )
        }
}
