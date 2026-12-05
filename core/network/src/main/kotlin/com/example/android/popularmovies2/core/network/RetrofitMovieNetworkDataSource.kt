package com.example.android.popularmovies2.core.network

import com.example.android.popularmovies2.core.model.Movie
import com.example.android.popularmovies2.core.model.MovieCategory
import com.example.android.popularmovies2.core.model.Review
import com.example.android.popularmovies2.core.model.Trailer
import com.example.android.popularmovies2.core.network.model.toDomain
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
}

/** TMDb path segment for each list. */
internal val MovieCategory.path: String
    get() = when (this) {
        MovieCategory.POPULAR -> "popular"
        MovieCategory.TOP_RATED -> "top_rated"
    }
