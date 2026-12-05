package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.database.WatchlistLocalDataSource
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.WatchStatus
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DefaultWatchlistRepositoryTest {
    private val now = Instant.parse("2026-12-05T10:00:00Z")
    private val local = mock<WatchlistLocalDataSource>()
    private val repository = DefaultWatchlistRepository(local, Clock.fixed(now, ZoneOffset.UTC))

    @Test
    fun movies_delegatesToLocal() {
        val expected: Flow<List<Movie>> = flowOf(emptyList())
        whenever(local.movies(WatchStatus.WATCHED)).thenReturn(expected)
        assertSame(expected, repository.movies(WatchStatus.WATCHED))
    }

    @Test
    fun status_delegatesToLocal() {
        val expected = flowOf(WatchStatus.WANT_TO_WATCH)
        whenever(local.status(4)).thenReturn(expected)
        assertSame(expected, repository.status(4))
    }

    @Test
    fun setStatus_storesItWithTheCurrentTime() = runTest {
        val movie = sampleMovie(1)
        repository.setStatus(movie, WatchStatus.WATCHED)
        verify(local).set(movie, WatchStatus.WATCHED, now.toEpochMilli())
    }

    @Test
    fun setStatusNull_takesTheMovieOff() = runTest {
        repository.setStatus(sampleMovie(2), null)
        verify(local).remove(2)
        verify(local, never()).set(any(), anyOrNull(), any())
    }

    @Test
    fun clear_delegatesToLocal() = runTest {
        repository.clear(WatchStatus.WANT_TO_WATCH)
        verify(local).clear(WatchStatus.WANT_TO_WATCH)
    }
}
