package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.database.CachedRatings
import io.github.tarekbohdima.cinescope.core.database.RatingsLocalDataSource
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.withTmdbRating
import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.RatingsNetworkDataSource
import java.time.Clock
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import timber.log.Timber

/**
 * [RatingsRepository] that reads through a Room cache (Repository + cache-aside). OMDb allows
 * 1,000 requests a day on the free key, so a movie's external ratings are fetched at most once
 * every [CACHE_TTL_MILLIS].
 */
internal class DefaultRatingsRepository @Inject constructor(
    private val movieNetwork: MovieNetworkDataSource,
    private val ratingsNetwork: RatingsNetworkDataSource,
    private val local: RatingsLocalDataSource,
    private val clock: Clock,
) : RatingsRepository {

    override suspend fun ratings(movie: Movie, imdbId: suspend () -> String?): MovieRatings {
        val cached = local.cached(movie.movieId)
        val external = if (cached != null && cached.isFresh()) {
            cached.ratings
        } else {
            refresh(movie.movieId, knownImdbId = imdbId, stale = cached)
        }
        return external.withTmdbRating(movie)
    }

    override suspend fun clearCache() = local.clear()

    /**
     * Younger than the TTL. A fetch time in the future (the device clock was ahead when it was
     * cached and has since been corrected) counts as stale, so the entry can't outlive the TTL.
     */
    private fun CachedRatings.isFresh() =
        clock.millis() - fetchedAtMillis in 0 until CACHE_TTL_MILLIS

    private suspend fun refresh(
        movieId: Int,
        knownImdbId: suspend () -> String?,
        stale: CachedRatings?,
    ): MovieRatings = try {
        val imdbId = stale?.imdbId ?: knownImdbId() ?: movieNetwork.imdbId(movieId)
        val ratings = imdbId?.let { ratingsNetwork.ratings(it) } ?: MovieRatings()
        local.save(movieId, CachedRatings(imdbId, ratings, clock.millis()))
        ratings
    } catch (e: CancellationException) {
        throw e
    } catch (
        // Network, HTTP and parsing errors all degrade to stale or TMDb-only ratings.
        @Suppress("TooGenericExceptionCaught")
        e: Exception,
    ) {
        Timber.w(e, "Refreshing ratings for movie %d failed", movieId)
        stale?.ratings ?: MovieRatings()
    }

    private companion object {
        val CACHE_TTL_MILLIS = TimeUnit.DAYS.toMillis(7)
    }
}
