package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import javax.inject.Inject

/**
 * [MovieRepository] backed by the network data source (a facade over `:core:network`, which
 * callers never see). This is where a cache would go.
 */
internal class DefaultMovieRepository @Inject constructor(
    private val network: MovieNetworkDataSource,
) : MovieRepository {
    override suspend fun movies(category: MovieCategory): List<Movie> = network.movies(category)

    override suspend fun reviews(movieId: Int): List<Review> = network.reviews(movieId)

    override suspend fun trailers(movieId: Int): List<Trailer> = network.trailers(movieId)
}
