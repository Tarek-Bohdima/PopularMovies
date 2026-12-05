package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.database.CachedRatings
import io.github.tarekbohdima.cinescope.core.database.RatingsLocalDataSource
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.RatingsNetworkDataSource
import java.time.Clock
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt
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

    override suspend fun ratings(movie: Movie): MovieRatings {
        val cached = local.cached(movie.movieId)
        val external = if (cached != null && cached.isFresh()) {
            cached.ratings
        } else {
            refresh(movie.movieId, stale = cached)
        }
        return external.withTmdbScore(movie.voteAverage)
    }

    private fun CachedRatings.isFresh() = clock.millis() - fetchedAtMillis < CACHE_TTL_MILLIS

    private suspend fun refresh(movieId: Int, stale: CachedRatings?): MovieRatings = try {
        val imdbId = stale?.imdbId ?: movieNetwork.imdbId(movieId)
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

    private fun MovieRatings.withTmdbScore(voteAverage: Double): MovieRatings {
        if (voteAverage <= 0.0) return this
        val tmdb = Rating(
            source = RatingSource.TMDB,
            value = String.format(Locale.ROOT, "%.1f/%d", voteAverage, TMDB_SCALE),
            score = (voteAverage * TMDB_SCALE).roundToInt().coerceIn(0, TMDB_SCALE * TMDB_SCALE),
        )
        return copy(ratings = (ratings.filter { it.source != RatingSource.TMDB } + tmdb))
    }

    private companion object {
        val CACHE_TTL_MILLIS = TimeUnit.DAYS.toMillis(7)
        const val TMDB_SCALE = 10
    }
}
