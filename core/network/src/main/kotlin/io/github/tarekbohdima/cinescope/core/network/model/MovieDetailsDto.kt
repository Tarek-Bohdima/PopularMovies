package io.github.tarekbohdima.cinescope.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * TMDb `movie/{id}` with `append_to_response` (credits, videos, reviews, recommendations,
 * similar, watch/providers): the whole detail screen in one request.
 */
@Serializable
internal data class MovieDetailsDto(
    @SerialName("id") val tmdbId: Int,
    @SerialName("tagline") val tagline: String? = null,
    @SerialName("runtime") val runtime: Int? = null,
    @SerialName("genres") val genres: List<GenreDto> = emptyList(),
    @SerialName("budget") val budget: Long? = null,
    @SerialName("revenue") val revenue: Long? = null,
    @SerialName("imdb_id") val imdbId: String? = null,
    @SerialName("credits") val credits: CreditsDto = CreditsDto(),
    @SerialName("videos") val videos: TrailerList = TrailerList(),
    @SerialName("reviews") val reviews: ReviewsList = ReviewsList(),
    @SerialName("recommendations") val recommendations: MoviesList = MoviesList(),
    @SerialName("similar") val similar: MoviesList = MoviesList(),
    @SerialName("watch/providers") val watchProviders: WatchProvidersDto = WatchProvidersDto(),
)

@Serializable
internal data class CreditsDto(
    @SerialName("cast") val cast: List<CastDto> = emptyList(),
    @SerialName("crew") val crew: List<CrewDto> = emptyList(),
)

@Serializable
internal data class CastDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String = "",
    @SerialName("character") val character: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
)

@Serializable
internal data class CrewDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String = "",
    @SerialName("job") val job: String? = null,
    @SerialName("department") val department: String? = null,
)

/** Providers per ISO 3166-1 region code, e.g. "US". */
@Serializable
internal data class WatchProvidersDto(
    @SerialName("results") val results: Map<String, RegionProvidersDto> = emptyMap(),
)

@Serializable
internal data class RegionProvidersDto(
    @SerialName("link") val link: String? = null,
    @SerialName("flatrate") val flatrate: List<ProviderDto> = emptyList(),
    @SerialName("free") val free: List<ProviderDto> = emptyList(),
    @SerialName("ads") val ads: List<ProviderDto> = emptyList(),
    @SerialName("rent") val rent: List<ProviderDto> = emptyList(),
    @SerialName("buy") val buy: List<ProviderDto> = emptyList(),
)

@Serializable
internal data class ProviderDto(
    @SerialName("provider_id") val id: Int,
    @SerialName("provider_name") val name: String = "",
    @SerialName("logo_path") val logoPath: String? = null,
    @SerialName("display_priority") val displayPriority: Int = Int.MAX_VALUE,
)
