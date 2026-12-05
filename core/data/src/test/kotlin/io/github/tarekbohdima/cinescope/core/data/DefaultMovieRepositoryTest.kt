package io.github.tarekbohdima.cinescope.core.data

import androidx.paging.testing.ErrorRecovery
import androidx.paging.testing.asSnapshot
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.MovieDetails
import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.MoviePage
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.atLeast
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DefaultMovieRepositoryTest {
    private val network = mock<MovieNetworkDataSource>()
    private val preferences = FakeUserPreferencesDataSource()
    private val repository = DefaultMovieRepository(network, watchRegion = { "DE" }, preferences)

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
        whenever(network.searchPage("dune", 1, false)).thenReturn(page(1, 1, 7))
        assertEquals(listOf(7), repository.search("dune", null).asSnapshot().map { it.movieId })
    }

    @Test
    fun searchInAGenre_keepsOnlyThatGenreAndSkipsPagesWithoutIt() = runTest {
        fun movie(id: Int, vararg genres: Int) = sampleMovie(id).copy(genreIds = genres.toList())
        whenever(network.searchPage("x", 1, false))
            .thenReturn(MoviePage(listOf(movie(1, 28), movie(2, 35)), 1, 4))
        whenever(
            network.searchPage("x", 2, false),
        ).thenReturn(MoviePage(listOf(movie(3, 35)), 2, 4))
        whenever(
            network.searchPage("x", 3, false),
        ).thenReturn(MoviePage(listOf(movie(4, 28)), 3, 4))
        whenever(
            network.searchPage("x", 4, false),
        ).thenReturn(MoviePage(listOf(movie(5, 35)), 4, 4))

        val movies = repository.search("x", genreId = 28).asSnapshot { appendScrollWhile { true } }

        assertEquals(listOf(1, 4), movies.map { it.movieId })
    }

    /** A fake TMDb search of 500 full pages where every [every]th page has one Action movie. */
    private suspend fun searchWithAMatchEvery(every: Int) {
        whenever(network.searchPage(eq("the"), any(), eq(false))).thenAnswer { call ->
            val page = call.getArgument<Int>(1)
            val movies = (0 until 20).map { i ->
                val genre = if (i == 0 && page % every == 0) 28 else 35
                sampleMovie(page * 100 + i).copy(genreIds = listOf(genre))
            }
            MoviePage(movies, page, totalPages = 500)
        }
    }

    @Test
    fun searchInAGenre_withNoMatch_stopsAtTheScanBudget() = runTest {
        searchWithAMatchEvery(Int.MAX_VALUE)

        val movies = repository.search("the", genreId = 28).asSnapshot {
            appendScrollWhile { true }
        }

        assertEquals(emptyList<Int>(), movies.map { it.movieId })
        verify(
            network,
            times(GenreFilteredSearch.MAX_SCANNED_PAGES),
        ).searchPage(eq("the"), any(), eq(false))
    }

    @Test
    fun searchInAGenre_withSparseMatches_staysWithinTheScanBudget() = runTest {
        searchWithAMatchEvery(3)

        val movies = repository.search("the", genreId = 28).asSnapshot {
            appendScrollWhile { true }
        }

        // Pages 3, 6 and 9 of the 10 scanned.
        assertEquals(listOf(300, 600, 900), movies.map { it.movieId })
        verify(
            network,
            times(GenreFilteredSearch.MAX_SCANNED_PAGES),
        ).searchPage(eq("the"), any(), eq(false))
    }

    @Test
    fun searchWithoutAGenre_hasNoScanBudget() = runTest {
        searchWithAMatchEvery(Int.MAX_VALUE)

        repository.search("the", genreId = null).asSnapshot { scrollTo(index = 300) }

        verify(network, atLeast(GenreFilteredSearch.MAX_SCANNED_PAGES + 1))
            .searchPage(eq("the"), any(), eq(false))
    }

    @Test
    fun moviesInGenre_pagesThroughTheGenre() = runTest {
        whenever(network.genrePage(28, 1, false)).thenReturn(page(1, 1, 8))
        assertEquals(listOf(8), repository.moviesInGenre(28).asSnapshot().map { it.movieId })
    }

    @Test
    fun search_followsTheAdultSettingAndStartsOverWhenItChanges() = runTest {
        whenever(network.searchPage("x", 1, false)).thenReturn(page(1, 1, 1))
        whenever(network.searchPage("x", 1, true)).thenReturn(page(1, 1, 1, 2))
        val results = repository.search("x", null)
        assertEquals(listOf(1), results.asSnapshot().map { it.movieId })

        preferences.setIncludeAdult(true)

        assertEquals(listOf(1, 2), results.asSnapshot().map { it.movieId })
    }

    @Test
    fun moviesInGenre_followsTheAdultSetting() = runTest {
        preferences.setIncludeAdult(true)
        whenever(network.genrePage(28, 1, true)).thenReturn(page(1, 1, 9))
        assertEquals(listOf(9), repository.moviesInGenre(28).asSnapshot().map { it.movieId })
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
    fun details_asksForTheUsersWatchRegion() = runTest {
        val expected = MovieDetails(movieId = 42, tagline = "t")
        whenever(network.details(42, "DE")).thenReturn(expected)
        assertEquals(expected, repository.details(42))
    }

    @Test
    fun aFailingPage_endsInAnErrorNotACrash() = runTest {
        whenever(network.searchPage(any(), any(), any())).thenThrow(RuntimeException("boom"))
        val movies = repository.search("x", null).asSnapshot(onError = {
            ErrorRecovery.RETURN_CURRENT_SNAPSHOT
        })
        assertEquals(emptyList<Int>(), movies.map { it.movieId })
    }
}
