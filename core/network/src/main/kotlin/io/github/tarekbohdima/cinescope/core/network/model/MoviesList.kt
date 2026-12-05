package io.github.tarekbohdima.cinescope.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One page of a TMDb movie list, search or discover result. */
@Serializable
internal data class MoviesList(
    @SerialName("results") val results: List<MovieDto> = emptyList(),
    @SerialName("page") val page: Int = 1,
    @SerialName("total_pages") val totalPages: Int = 1,
)
