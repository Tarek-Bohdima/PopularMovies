package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.network.model.ExternalIdsDto
import io.github.tarekbohdima.cinescope.core.network.model.MoviesList
import io.github.tarekbohdima.cinescope.core.network.model.ReviewsList
import io.github.tarekbohdima.cinescope.core.network.model.TrailerList
import retrofit2.http.GET
import retrofit2.http.Path

/** TMDb v3 `movie/` endpoints. The API key is added by [ApiKeyInterceptor], not per call. */
internal interface MovieApi {
    @GET("{path}")
    suspend fun getMoviesByPath(@Path("path") path: String): MoviesList

    @GET("{id}/reviews")
    suspend fun getReviews(@Path("id") movieId: Int): ReviewsList

    @GET("{id}/videos")
    suspend fun getTrailers(@Path("id") movieId: Int): TrailerList

    @GET("{id}/external_ids")
    suspend fun getExternalIds(@Path("id") movieId: Int): ExternalIdsDto
}
