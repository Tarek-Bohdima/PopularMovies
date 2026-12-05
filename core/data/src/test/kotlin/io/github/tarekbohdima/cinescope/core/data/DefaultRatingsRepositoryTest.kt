package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.database.CachedRatings
import io.github.tarekbohdima.cinescope.core.database.RatingsLocalDataSource
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.RatingsNetworkDataSource
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DefaultRatingsRepositoryTest {
    private val now = TimeUnit.DAYS.toMillis(100)
    private val movieNetwork = mock<MovieNetworkDataSource>()
    private val ratingsNetwork = mock<RatingsNetworkDataSource>()
    private val local = mock<RatingsLocalDataSource>()
    private val clock = Clock.fixed(Instant.ofEpochMilli(now), ZoneOffset.UTC)
    private val repository = DefaultRatingsRepository(movieNetwork, ratingsNetwork, local, clock)

    // sampleMovie's voteAverage is 7.5, so TMDb's card is always appended last.
    private val movie = sampleMovie(1)
    private val tmdb = Rating(RatingSource.TMDB, "7.5/10", 75)
    private val imdb = Rating(RatingSource.IMDB, "8.8/10", 88)
    private val metacritic = Rating(RatingSource.METACRITIC, "74/100", 74)

    @Test
    fun freshCache_isServedWithoutTouchingTheNetwork() = runTest {
        whenever(local.cached(1)).thenReturn(cached(listOf(imdb), ageDays = 6))
        val ratings = repository.ratings(movie) { error("A fresh cache must not wait for an id") }
        assertEquals(MovieRatings(listOf(imdb, tmdb)), ratings)
        verify(movieNetwork, never()).imdbId(any())
        verify(ratingsNetwork, never()).ratings(any())
    }

    @Test
    fun noCache_looksUpTheImdbIdFetchesAndSaves() = runTest {
        whenever(local.cached(1)).thenReturn(null)
        whenever(movieNetwork.imdbId(1)).thenReturn("tt1")
        whenever(ratingsNetwork.ratings("tt1")).thenReturn(MovieRatings(listOf(imdb, metacritic)))

        assertEquals(MovieRatings(listOf(imdb, metacritic, tmdb)), repository.ratings(movie))
        verify(local).save(1, CachedRatings("tt1", MovieRatings(listOf(imdb, metacritic)), now))
    }

    @Test
    fun aKnownImdbId_skipsTheLookup() = runTest {
        whenever(local.cached(1)).thenReturn(null)
        whenever(ratingsNetwork.ratings("tt9")).thenReturn(MovieRatings(listOf(imdb)))

        assertEquals(MovieRatings(listOf(imdb, tmdb)), repository.ratings(movie) { "tt9" })
        verify(movieNetwork, never()).imdbId(any())
        verify(local).save(1, CachedRatings("tt9", MovieRatings(listOf(imdb)), now))
    }

    @Test
    fun staleCache_isRefreshedReusingTheCachedImdbId() = runTest {
        whenever(local.cached(1)).thenReturn(cached(listOf(imdb), ageDays = 8))
        whenever(ratingsNetwork.ratings("tt1")).thenReturn(MovieRatings(listOf(metacritic)))

        val ratings = repository.ratings(movie) { error("The cached id comes first") }
        assertEquals(MovieRatings(listOf(metacritic, tmdb)), ratings)
        verify(movieNetwork, never()).imdbId(any())
    }

    @Test
    fun noIdFromTheCaller_fallsBackToTheLookup() = runTest {
        whenever(local.cached(1)).thenReturn(null)
        whenever(movieNetwork.imdbId(1)).thenReturn("tt1")
        whenever(ratingsNetwork.ratings("tt1")).thenReturn(MovieRatings(listOf(imdb)))
        assertEquals(MovieRatings(listOf(imdb, tmdb)), repository.ratings(movie) { null })
    }

    @Test
    fun cacheFromTheFuture_countsAsStale() = runTest {
        // Fetched while the device clock was a day ahead; the clock has since been corrected.
        whenever(local.cached(1)).thenReturn(cached(listOf(imdb), ageDays = -1))
        whenever(ratingsNetwork.ratings("tt1")).thenReturn(MovieRatings(listOf(metacritic)))

        assertEquals(MovieRatings(listOf(metacritic, tmdb)), repository.ratings(movie))
        verify(local).save(1, CachedRatings("tt1", MovieRatings(listOf(metacritic)), now))
    }

    @Test
    fun staleCache_isServedWhenTheRefreshFails() = runTest {
        whenever(local.cached(1)).thenReturn(cached(listOf(imdb), ageDays = 8))
        whenever(ratingsNetwork.ratings("tt1")).thenAnswer { throw IOException("limit") }

        assertEquals(MovieRatings(listOf(imdb, tmdb)), repository.ratings(movie))
        verify(local, never()).save(any(), any())
    }

    @Test
    fun noCacheAndAFailure_fallsBackToTmdbOnly() = runTest {
        whenever(local.cached(1)).thenReturn(null)
        whenever(movieNetwork.imdbId(1)).thenAnswer { throw IOException("offline") }
        assertEquals(MovieRatings(listOf(tmdb)), repository.ratings(movie))
    }

    @Test
    fun noImdbId_cachesTheEmptyResultWithoutCallingOmdb() = runTest {
        whenever(local.cached(1)).thenReturn(null)
        whenever(movieNetwork.imdbId(1)).thenReturn(null)

        assertEquals(MovieRatings(listOf(tmdb)), repository.ratings(movie))
        verify(ratingsNetwork, never()).ratings(any())
        verify(local).save(1, CachedRatings(null, MovieRatings(), now))
    }

    @Test
    fun unratedMovie_getsNoTmdbCard() = runTest {
        whenever(local.cached(2)).thenReturn(null)
        whenever(movieNetwork.imdbId(2)).thenReturn(null)
        assertEquals(MovieRatings(), repository.ratings(sampleMovie(2).copy(voteAverage = 0.0)))
    }

    private fun cached(ratings: List<Rating>, ageDays: Long) = CachedRatings(
        imdbId = "tt1",
        ratings = MovieRatings(ratings),
        fetchedAtMillis = now - TimeUnit.DAYS.toMillis(ageDays),
    )

    @Test
    fun clearCache_emptiesTheLocalCache() = runTest {
        repository.clearCache()
        verify(local).clear()
    }
}
