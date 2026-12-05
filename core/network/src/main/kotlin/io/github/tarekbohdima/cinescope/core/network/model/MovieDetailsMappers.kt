package io.github.tarekbohdima.cinescope.core.network.model

import io.github.tarekbohdima.cinescope.core.model.CastMember
import io.github.tarekbohdima.cinescope.core.model.CrewMember
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieDetails
import io.github.tarekbohdima.cinescope.core.model.WatchProvider
import io.github.tarekbohdima.cinescope.core.model.WatchProviders

private const val DIRECTOR = "Director"
private const val WRITING = "Writing"
private const val MAX_CAST = 20
private const val MAX_WRITERS = 3

/** Wire → domain (Mapper), with [region]'s watch providers only. */
internal fun MovieDetailsDto.toDomain(region: String): MovieDetails = MovieDetails(
    movieId = tmdbId,
    tagline = tagline?.takeIf { it.isNotBlank() },
    runtimeMinutes = runtime?.takeIf { it > 0 },
    genres = genres.map { it.toDomain() },
    budget = budget?.takeIf { it > 0 },
    revenue = revenue?.takeIf { it > 0 },
    imdbId = imdbId?.takeIf { it.isNotBlank() },
    cast = credits.cast.distinctBy { it.id }.take(MAX_CAST).map { it.toDomain() },
    crew = credits.keyCrew(),
    trailers = videos.results.map { it.toDomain() },
    reviews = reviews.results.map { it.toDomain() },
    recommendations = recommendations.relatedTo(tmdbId),
    similar = similar.relatedTo(tmdbId),
    watchProviders = watchProviders.results[region]?.toDomain()?.takeUnless { it.isEmpty },
)

private fun CastDto.toDomain() = CastMember(
    id = id,
    name = name,
    character = character?.takeIf { it.isNotBlank() },
    profilePath = profilePath?.takeIf { it.isNotBlank() },
)

/**
 * The directors, then up to [MAX_WRITERS] writers, each person once per role: a writer-director
 * is credited on both lines.
 */
private fun CreditsDto.keyCrew(): List<CrewMember> {
    val directors = crew.filter { it.job == DIRECTOR }.distinctBy { it.id }
    val writers = crew.filter { it.department == WRITING }.distinctBy { it.id }.take(MAX_WRITERS)
    return (directors + writers).map {
        CrewMember(id = it.id, name = it.name, job = it.job.orEmpty())
    }
}

/** The list without repeats or the movie itself (rows key their cards by id). */
private fun MoviesList.relatedTo(movieId: Int): List<Movie> =
    results.map { it.toDomain() }.distinctBy { it.movieId }.filter { it.movieId != movieId }

private fun RegionProvidersDto.toDomain() = WatchProviders(
    link = link,
    stream = flatrate.toDomain(),
    // Free and ad-supported are both "watch for free".
    free = (free + ads).toDomain(),
    rent = rent.toDomain(),
    buy = buy.toDomain(),
)

private fun List<ProviderDto>.toDomain(): List<WatchProvider> = distinctBy { it.id }
    .sortedBy { it.displayPriority }
    .map { WatchProvider(id = it.id, name = it.name.trim(), logoPath = it.logoPath) }
