package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.MovieRatings

/** External (non-TMDb) ratings of a movie, looked up by its IMDb id. */
interface RatingsNetworkDataSource {
    /**
     * The ratings OMDb has for [imdbId]; empty when OMDb doesn't know the movie.
     *
     * @throws java.io.IOException when OMDb can't answer (network, quota or key problems), so
     * callers don't cache a temporary failure as "no ratings".
     */
    suspend fun ratings(imdbId: String): MovieRatings
}
