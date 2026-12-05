package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.database.FavoritesLocalDataSource
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DefaultFavoritesRepositoryTest {
    private val local = mock<FavoritesLocalDataSource>()
    private val repository = DefaultFavoritesRepository(local)

    @Test
    fun favorites_delegatesToLocal() {
        val expected: Flow<List<Movie>> = flowOf(emptyList())
        whenever(local.favorites()).thenReturn(expected)
        assertSame(expected, repository.favorites())
    }

    @Test
    fun isFavorite_delegatesToLocal() {
        val expected = flowOf(true)
        whenever(local.isFavorite(9)).thenReturn(expected)
        assertSame(expected, repository.isFavorite(9))
    }

    @Test
    fun add_persistsViaLocal() = runTest {
        val movie = sampleMovie(1)
        repository.add(movie)
        verify(local).add(movie)
    }

    @Test
    fun remove_deletesByTmdbId() = runTest {
        repository.remove(sampleMovie(2).copy(isFavorite = true))
        verify(local).remove(2)
    }

    @Test
    fun clear_clearsViaLocal() = runTest {
        repository.clear()
        verify(local).clear()
    }
}
