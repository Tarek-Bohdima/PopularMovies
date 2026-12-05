package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.network.model.toDomain
import java.io.IOException
import javax.inject.Inject

/** [RatingsNetworkDataSource] over OMDb; maps the DTO to domain types at this edge. */
internal class OmdbRatingsNetworkDataSource @Inject constructor(private val api: OmdbApi) :
    RatingsNetworkDataSource {
    override suspend fun ratings(imdbId: String): MovieRatings {
        val movie = api.movie(imdbId, tomatoes = true)
        if (movie.response.equals("False", ignoreCase = true)) {
            // OMDb answers HTTP 200 with Response=False both for unknown movies and for problems
            // such as a reached daily limit. Only the former is a real "no ratings". "Error
            // getting data." is ambiguous (OMDb also sends it for backend trouble), so it is
            // treated as a failure: retried next time instead of cached as empty for a week.
            if (movie.error in NOT_FOUND_ERRORS) return MovieRatings()
            throw IOException("OMDb lookup failed: ${movie.error}")
        }
        return movie.toDomain()
    }

    private companion object {
        val NOT_FOUND_ERRORS = setOf("Movie not found!", "Incorrect IMDb ID.")
    }
}
