package io.github.tarekbohdima.cinescope.core.data

import androidx.paging.testing.ErrorRecovery
import androidx.paging.testing.asSnapshot
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.MoviePage
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DefaultMovieRepositoryTest {
    private val network = mock<MovieNetworkDataSource>()
    private val repository = DefaultMovieRepository(network)

    private fun page(page: Int, totalPages: Int, vararg ids: Int) =
        MoviePage(ids.map(::sampleMovie), page, totalPages)

    @Test
    fun movies_isTheFirstPageOfEveryCategory() = runTest {
        MovieCategory.entries.forEachIndexed { i, category ->
            whenever(network.moviePage(category, 1)).thenReturn(page(1, 5, i))
            assertEquals(listOf(i), repository.movies(category).map { it.movieId })
        }
    }

    @Test
    fun pagedMovies_loadsFollowingPages() = runTest {
        whenever(network.moviePage(MovieCategory.POPULAR, 1)).thenReturn(page(1, 2, 1, 2))
        whenever(network.moviePage(MovieCategory.POPULAR, 2)).thenReturn(page(2, 2, 3, 4))

        val movies = repository.pagedMovies(MovieCategory.POPULAR).asSnapshot {
            appendScrollWhile { true }
        }

        assertEquals(listOf(1, 2, 3, 4), movies.map { it.movieId })
    }

    @Test
    fun pagedMovies_dropsAMovieRepeatedOnALaterPage() = runTest {
        whenever(network.moviePage(MovieCategory.POPULAR, 1)).thenReturn(page(1, 2, 1, 2))
        whenever(network.moviePage(MovieCategory.POPULAR, 2)).thenReturn(page(2, 2, 2, 3))

        val movies = repository.pagedMovies(MovieCategory.POPULAR).asSnapshot {
            appendScrollWhile { true }
        }

        assertEquals(listOf(1, 2, 3), movies.map { it.movieId })
    }

    @Test
    fun search_pagesThroughTheQuery() = runTest {
        whenever(network.searchPage("dune", 1)).thenReturn(page(1, 1, 7))
        assertEquals(listOf(7), repository.search("dune", null).asSnapshot().map { it.movieId })
    }

    @Test
    fun searchInAGenre_keepsOnlyThatGenreAndSkipsPagesWithoutIt() = runTest {
        fun movie(id: Int, vararg genres: Int) = sampleMovie(id).copy(genreIds = genres.toList())
        whenever(network.searchPage("x", 1))
            .thenReturn(MoviePage(listOf(movie(1, 28), movie(2, 35)), 1, 4))
        whenever(network.searchPage("x", 2)).thenReturn(MoviePage(listOf(movie(3, 35)), 2, 4))
        whenever(network.searchPage("x", 3)).thenReturn(MoviePage(listOf(movie(4, 28)), 3, 4))
        whenever(network.searchPage("x", 4)).thenReturn(MoviePage(listOf(movie(5, 35)), 4, 4))

        val movies = repository.search("x", genreId = 28).asSnapshot { appendScrollWhile { true } }

        assertEquals(listOf(1, 4), movies.map { it.movieId })
    }

    @Test
    fun moviesInGenre_pagesThroughTheGenre() = runTest {
        whenever(network.genrePage(28, 1)).thenReturn(page(1, 1, 8))
        assertEquals(listOf(8), repository.moviesInGenre(28).asSnapshot().map { it.movieId })
    }

    @Test
    fun genres_areFetchedOnce() = runTest {
        val genres = listOf(Genre(28, "Action"))
        whenever(network.genres()).thenReturn(genres)
        assertEquals(genres, repository.genres())
        assertEquals(genres, repository.genres())
        verify(network, times(1)).genres()
    }

    @Test
    fun genres_anEmptyAnswerIsAskedAgain() = runTest {
        whenever(network.genres()).thenReturn(emptyList())
        repository.genres()
        repository.genres()
        verify(network, times(2)).genres()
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

    @Test
    fun aFailingPage_endsInAnErrorNotACrash() = runTest {
        whenever(network.searchPage(any(), any())).thenThrow(RuntimeException("boom"))
        val movies = repository.search("x", null).asSnapshot(onError = {
            ErrorRecovery.RETURN_CURRENT_SNAPSHOT
        })
        assertEquals(emptyList<Int>(), movies.map { it.movieId })
    }
}
