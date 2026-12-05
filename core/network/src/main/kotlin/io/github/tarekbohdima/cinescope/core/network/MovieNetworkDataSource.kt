package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer

/**
 * Remote movie data, in domain types. The only public type of `:core:network` besides the
 * domain model: the Retrofit implementation, API and DTOs are internal.
 */
interface MovieNetworkDataSource {
    /** The movies in [category], with no repeated ids. */
    suspend fun movies(category: MovieCategory): List<Movie>

    suspend fun reviews(movieId: Int): List<Review>

    suspend fun trailers(movieId: Int): List<Trailer>

    /** The movie's IMDb id (e.g. "tt1375666"), or null when TMDb doesn't have one. */
    suspend fun imdbId(movieId: Int): String?
}
