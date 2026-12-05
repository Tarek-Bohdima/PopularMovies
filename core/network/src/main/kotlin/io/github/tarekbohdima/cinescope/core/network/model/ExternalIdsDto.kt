package io.github.tarekbohdima.cinescope.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** TMDb `movie/{id}/external_ids`; only the IMDb id is used. */
@Serializable
internal data class ExternalIdsDto(@SerialName("imdb_id") val imdbId: String? = null)
