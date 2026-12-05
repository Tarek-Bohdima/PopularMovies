package com.example.android.popularmovies2.core.database

import com.example.android.popularmovies2.core.testing.sampleMovie
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class RoomFavoritesLocalDataSourceTest {
    private val dao = mock<MovieDao>()
    private val source = RoomFavoritesLocalDataSource(dao)

    @Test
    fun favorites_mapsEntitiesToDomainMarkedFavorite() = runTest {
        whenever(dao.getAllMovies()).thenReturn(flowOf(listOf(sampleEntity(1), sampleEntity(2))))
        val emitted = source.favorites().toList().single()
        assertEquals(listOf(1, 2), emitted.map { it.movieId })
        assertEquals(sampleMovie(1).copy(isFavorite = true), emitted.first())
    }

    @Test
    fun isFavorite_passesThroughDao() = runTest {
        whenever(dao.isFavorite(42)).thenReturn(flowOf(true))
        assertEquals(listOf(true), source.isFavorite(42).toList())
    }

    @Test
    fun add_mapsDomainToEntityWithGeneratedKey() = runTest {
        source.add(sampleMovie(7))
        verify(dao).insertMovie(sampleEntity(7))
    }

    @Test
    fun remove_deletesByTmdbId() = runTest {
        source.remove(7)
        verify(dao).deleteByTmdbId(7)
    }

    @Test
    fun clear_deletesAll() = runTest {
        source.clear()
        verify(dao).deleteAllMovies()
    }

    private fun sampleEntity(id: Int) = MovieEntity(
        id = 0L,
        tmdbId = id,
        originalTitle = "title-$id",
        posterPath = "/p$id.jpg",
        backdropPath = "/b$id.jpg",
        overview = "overview $id",
        voteAverage = 7.5,
        releaseDate = "2024-01-01",
    )
}
