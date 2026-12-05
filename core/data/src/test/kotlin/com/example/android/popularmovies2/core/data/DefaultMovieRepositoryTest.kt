package com.example.android.popularmovies2.core.data

import com.example.android.popularmovies2.core.model.MovieCategory
import com.example.android.popularmovies2.core.model.Review
import com.example.android.popularmovies2.core.model.Trailer
import com.example.android.popularmovies2.core.network.MovieNetworkDataSource
import com.example.android.popularmovies2.core.testing.sampleMovie
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class DefaultMovieRepositoryTest {
    private val network = mock<MovieNetworkDataSource>()
    private val repository = DefaultMovieRepository(network)

    @Test
    fun movies_delegatesToNetworkForEveryCategory() = runTest {
        MovieCategory.entries.forEachIndexed { i, category ->
            val expected = listOf(sampleMovie(i))
            whenever(network.movies(category)).thenReturn(expected)
            assertEquals(expected, repository.movies(category))
        }
    }

    @Test
    fun reviews_delegatesToNetwork() = runTest {
        val expected = listOf(Review(commentId = "r"))
        whenever(network.reviews(42)).thenReturn(expected)
        assertEquals(expected, repository.reviews(42))
    }

    @Test
    fun trailers_delegatesToNetwork() = runTest {
        val expected = listOf(Trailer(key = "k"))
        whenever(network.trailers(42)).thenReturn(expected)
        assertEquals(expected, repository.trailers(42))
    }
}
