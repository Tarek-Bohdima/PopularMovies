package io.github.tarekbohdima.cinescope.core.database

import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class RoomRatingsLocalDataSourceTest {
    private val dao = mock<RatingsDao>()
    private val source = RoomRatingsLocalDataSource(dao)

    @Test
    fun cached_isNullWhenNeverFetched() = runTest {
        whenever(dao.lookup(1)).thenReturn(null)
        assertNull(source.cached(1))
    }

    @Test
    fun cached_mapsRowsInDisplayOrderAndSkipsUnknownSources() = runTest {
        whenever(dao.lookup(1)).thenReturn(RatingsLookupEntity(1, "tt1", "https://rt", 500L))
        whenever(dao.ratings(1)).thenReturn(
            listOf(
                RatingEntity(1, "METACRITIC", "74/100", 74),
                RatingEntity(1, "LETTERBOXD", "4.1/5", 82),
                RatingEntity(1, "IMDB", "8.8/10", 88),
            ),
        )
        assertEquals(
            CachedRatings(
                imdbId = "tt1",
                ratings = MovieRatings(
                    listOf(
                        Rating(RatingSource.IMDB, "8.8/10", 88),
                        Rating(RatingSource.METACRITIC, "74/100", 74),
                    ),
                    rottenTomatoesUrl = "https://rt",
                ),
                fetchedAtMillis = 500L,
            ),
            source.cached(1),
        )
    }

    @Test
    fun save_replacesTheMoviesLookupAndRatings() = runTest {
        source.save(
            7,
            CachedRatings(
                imdbId = "tt7",
                ratings = MovieRatings(listOf(Rating(RatingSource.IMDB, "7.0/10", 70)), null),
                fetchedAtMillis = 9L,
            ),
        )
        verify(dao).replace(
            RatingsLookupEntity(7, "tt7", null, 9L),
            listOf(RatingEntity(7, "IMDB", "7.0/10", 70)),
        )
    }

    @Test
    fun clear_emptiesBothTables() = runTest {
        source.clear()
        verify(dao).clear()
    }
}
