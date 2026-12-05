package io.github.tarekbohdima.cinescope.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The parts of OMDb's `?i=<imdbId>&tomatoes=true` response the app uses. */
@Serializable
internal data class OmdbMovieDto(
    @SerialName("Response") val response: String? = null,
    @SerialName("Error") val error: String? = null,
    @SerialName("Ratings") val ratings: List<OmdbRatingDto> = emptyList(),
    @SerialName("tomatoURL") val tomatoUrl: String? = null,
)

/** One entry of OMDb's `Ratings`, e.g. `{"Source": "Metacritic", "Value": "74/100"}`. */
@Serializable
internal data class OmdbRatingDto(
    @SerialName("Source") val source: String,
    @SerialName("Value") val value: String,
)
