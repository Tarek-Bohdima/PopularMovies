package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer

/**
 * The TMDb catalog (remote, read-only). ViewModels depend on this interface; the implementation is
 * internal to `:core:data` and bound by Hilt. Favorites are a separate concern:
 * [FavoritesRepository].
 */
interface MovieRepository {
    suspend fun movies(category: MovieCategory): List<Movie>

    suspend fun reviews(movieId: Int): List<Review>

    suspend fun trailers(movieId: Int): List<Trailer>
}
