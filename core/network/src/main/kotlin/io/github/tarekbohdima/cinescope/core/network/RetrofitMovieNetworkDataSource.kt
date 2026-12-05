package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.network.model.toDomain
import javax.inject.Inject

/** [MovieNetworkDataSource] over Retrofit; maps DTOs to domain types at this edge. */
internal class RetrofitMovieNetworkDataSource @Inject constructor(private val api: MovieApi) :
    MovieNetworkDataSource {

    // TMDb list endpoints can repeat an entry. Movie ids must be unique downstream (the Compose
    // grid keys items by movieId and throws on a duplicate key), so drop repeats here, at the
    // data edge, keeping the first occurrence.
    override suspend fun movies(category: MovieCategory): List<Movie> =
        api.getMoviesByPath(category.path).results
            .map { it.toDomain() }
            .distinctBy(Movie::movieId)

    override suspend fun reviews(movieId: Int): List<Review> =
        api.getReviews(movieId).results.map { it.toDomain() }

    override suspend fun trailers(movieId: Int): List<Trailer> =
        api.getTrailers(movieId).results.map { it.toDomain() }

    override suspend fun imdbId(movieId: Int): String? =
        api.getExternalIds(movieId).imdbId?.takeIf { it.isNotBlank() }
}

/** TMDb path segment for each list. */
internal val MovieCategory.path: String
    get() = when (this) {
        MovieCategory.POPULAR -> "popular"
        MovieCategory.TOP_RATED -> "top_rated"
    }
